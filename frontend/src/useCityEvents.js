import { useEffect, useRef, useState } from 'react'
import { Client } from '@stomp/stompjs'

export function useCityEvents() {
  const [revision, setRevision] = useState(0)
  const clientRef = useRef(null)

  useEffect(() => {
    const protocol = window.location.protocol === 'https:' ? 'wss:' : 'ws:'
    const client = new Client({
      brokerURL: `${protocol}//${window.location.host}/ws`,
      reconnectDelay: 3000,
      onConnect: () => {
        client.subscribe('/topic/cities', () => setRevision((value) => value + 1))
      },
    })
    clientRef.current = client
    client.activate()
    return () => client.deactivate()
  }, [])

  return revision
}

