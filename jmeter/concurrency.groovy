import groovy.json.JsonOutput
import groovy.json.JsonSlurper
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse
import java.time.Duration
import java.util.concurrent.ThreadLocalRandom
import org.apache.jmeter.services.FileServer

def runScenario = {
    def action = args[0]
    def state = action == 'setup' ? [:] : props.get('city-test-state')
    def json = new JsonSlurper()

    def request = { method, path, token = null, body = null, type = 'application/json' ->
        def builder = HttpRequest.newBuilder(URI.create(state.url + path)).timeout(Duration.ofSeconds(15))
        if (token) builder.header('Authorization', "Bearer " + token)
        if (body != null) builder.header('Content-Type', type)
        def publisher = body == null ? HttpRequest.BodyPublishers.noBody() : HttpRequest.BodyPublishers.ofString(body)
        state.client.send(builder.method(method, publisher).build(), HttpResponse.BodyHandlers.ofString())
    }
    def read = { response, status ->
        assert response.statusCode() == status : response.body()
        json.parseText(response.body())
    }
    def city = { suffix, offset ->
        [name: state.prefix + suffix, coordinates: [x: state.x, y: offset], area: 10, population: 100, capital: false]
    }

    if (action == 'setup') {
        props.remove('city-test-state')
        state.url = props.getProperty('city.url', 'http://localhost:8080')
        state.client = HttpClient.newBuilder().version(HttpClient.Version.HTTP_1_1)
                .connectTimeout(Duration.ofSeconds(5)).build()
        state.prefix = "jmeter-${UUID.randomUUID()}-".toString()
        state.x = ThreadLocalRandom.current().nextInt(100000, Integer.MAX_VALUE)
        state.codes = new java.util.concurrent.ConcurrentHashMap()

        state.tokens = ['user', 'admin'].collect { account ->
            def payload = JsonOutput.toJson([
                    username: props.getProperty("city.${account}", account),
                    password: props.getProperty("city.${account}.password", account)
            ])
            read(request('POST', '/api/auth/login', null, payload), 200).token
        }
        state.seeds = [update: 3, delete: 4, left: 5, right: 6].collectEntries { suffix, offset ->
            def saved = read(request('POST', '/api/cities', state.tokens[0], JsonOutput.toJson(city(suffix, offset))), 201)
            [(suffix): [id: saved.id, name: saved.name, coordinateId: saved.coordinates.id,
                        population: saved.population, version: saved.version]]
        }
        def file = new File(FileServer.getFileServer().getBaseDir(), 'data/cities-import.json')
        def records = json.parse(file)
        records.eachWithIndex { record, index ->
            record.name = state.prefix + "import-" + index
            record.coordinates = [x: state.x, y: 10 + index]
            if (record.governor) record.governor.name = state.prefix + record.governor.name
        }
        state.importCount = records.size()
        state.importJson = JsonOutput.toJson(records)
        props.put('city-test-state', state)
        return
    }

    assert state != null : 'Setup failed.'
    def count = { suffix ->
        read(request('GET', "/api/cities?name=${state.prefix}${suffix}", state.tokens[0]), 200)
    }
    if (action == 'verify') {
        try {
            def codes = state.codes
            assert codes.create?.sort() == [201, 409]
            assert codes.update?.sort() == [200, 409]
            assert codes['update-unique']?.sort() == [200, 409]
            assert codes.delete?.sort() in [[204, 404], [204, 409]]
            assert codes['import']?.sort() == [201, 409]

            assert count('create').totalElements == 1
            def updated = count('update').content[0]
            assert updated.version == state.seeds.update.version + 1
            assert updated.area in [20, 21]
            assert count('unique').totalElements == 1
            assert count('left').totalElements + count('right').totalElements == 1
            assert count('delete').totalElements == 0
            for (int index = 0; index < state.importCount; index++) {
                assert count("import-" + index).totalElements == 1
            }
        } finally {
            props.remove('city-test-state')
        }
        return
    }

    def worker = ctx.getThreadNum()
    def token = state.tokens[worker]
    def response
    switch (action) {
        case 'create':
            response = request('POST', '/api/cities', token, JsonOutput.toJson(city('create', worker + 1)))
            break
        case 'update':
        case 'update-unique':
            def seed = action == 'update' ? state.seeds.update : state.seeds[worker == 0 ? 'left' : 'right']
            def name = action == 'update' ? seed.name : state.prefix + 'unique'
            def payload = [name: name, coordinateId: seed.coordinateId, area: 20 + worker,
                           population: seed.population, capital: false, version: seed.version]
            response = request('PUT', "/api/cities/" + seed.id, token, JsonOutput.toJson(payload))
            break
        case 'delete':
            response = request('DELETE', "/api/cities/" + state.seeds.delete.id, token)
            break
        case 'import':
            def boundary = state.prefix
            def body = "--${boundary}\r\nContent-Disposition: form-data; name=\"file\"; filename=\"cities.json\"\r\n" +
                    "Content-Type: application/json\r\n\r\n${state.importJson}\r\n--${boundary}--\r\n"
            response = request('POST', '/api/imports', token, body, "multipart/form-data; boundary=${boundary}")
            break
        default:
            throw new IllegalArgumentException(action)
    }

    def code = response.statusCode()
    state.codes.computeIfAbsent(action) { new java.util.concurrent.ConcurrentLinkedQueue<Integer>() }.add(code)
    SampleResult.setResponseCode(code.toString())
    SampleResult.setResponseData(response.body(), 'UTF-8')
    def allowed = [create: [201, 409], update: [200, 409], 'update-unique': [200, 409],
                   delete: [204, 404, 409], 'import': [201, 409]]
    assert code in allowed[action] : response.body()
}

try {
    runScenario()
} catch (AssertionError | Exception failure) {
    SampleResult.setSuccessful(false)
    SampleResult.setResponseCode('500')
    SampleResult.setResponseMessage(failure.message ?: failure.class.simpleName)
}
