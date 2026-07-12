# Architecture

YazidSphere follows database-per-service ownership and separates synchronous query traffic from asynchronous business workflow events. The gateway supplies correlation IDs; event envelopes preserve them across Kafka boundaries. No service reads another service's data store.
