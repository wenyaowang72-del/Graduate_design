for mac:

1. brew install redis
2. brew services start redis
3. remove data.redis.password in application.yaml(redis do not have password in default)

If you prefer not to run Redis as a system service and you haven't changed the Redis password in application.yaml. Use:

```bash
redis-server --requirepass 123
```

to start redis manually 
