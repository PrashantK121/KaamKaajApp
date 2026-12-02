# KaamKaaj admin panel

Internal web panel for the support team (React + Vite).

Pages: provider verification · category request queue · categories · reported listings · subscriptions.

```bash
npm install
npm run dev     # http://localhost:5173, proxies /v1 to the api-gateway on :8080
```

Auth: admin staff log in via auth-service (ADMIN role) (TODO: SSO / Cognito for staff).
