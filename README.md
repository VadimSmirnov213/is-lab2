# City Information System

Нужны JDK 17, Docker Compose и доступ к интернету для первой сборки.

```bash
docker compose up -d --wait
./mvnw spring-boot:run
```

Откройте http://localhost:8080. Для локального входа используйте `user/user` или `admin/admin`.

Сценарий запускается в JMeter 5.6.3 при работающем приложении.

```bash
cd jmeter
jmeter -n -t city-concurrent.jmx -l "run-$(date +%s).jtl"
```
