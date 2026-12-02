import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';

export default defineConfig({
  plugins: [react()],
  // /v1 calls go to the api-gateway, which routes them to the right microservice.
  server: { port: 5173, proxy: { '/v1': 'http://localhost:8080' } },
});
