# How to Expose Groovetrail to Your Network

### Step 1: Configure the Project to Run on Your Server's IP Address

In `webapp/src/main/resources/application.properties`:

```properties
# Set the allowed CORS origins
cors.allowed-origins=http://localhost:3000,http://<YOUR_IP>:3000
```

In `webapp/src/main/frontend/.env`:

```env
# Set the backend server URL
REACT_APP_BACKEND_SERVER_URL=http://<YOUR_IP>:8080
```

In `webapp/src/main/frontend/package.json`:

```json
{
  "proxy": "http://<YOUR_IP>:8080"
}
```

> 💡 **Tip**  
> Use `ip a | grep inet` on Linux to find out your IP address.

> ⚠️ **Caution**  
> Be aware of the potential risks when exposing your development server to a network.

