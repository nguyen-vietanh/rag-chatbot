# RAG Chatbot

## Run production-like locally

The whole app runs in containers behind nginx at `https://localhost`.

Prerequisites: Docker, [mkcert](https://github.com/FiloSottile/mkcert).

1. Create a trusted certificate for `localhost` (once):

   ```bash
   mkcert -install
   mkcert -cert-file certs/localhost.pem -key-file certs/localhost-key.pem localhost 127.0.0.1 ::1
   ```

2. Create the secrets file and fill in `LLM_API_KEY` and `JWT_SECRET`:

   ```bash
   cp rag_chatbot_backend/.env.example rag_chatbot_backend/.env
   ```

3. Build and start:

   ```bash
   docker compose --profile app up --build
   ```

4. Open `https://localhost`. Verification emails arrive in Mailpit at `http://localhost:8025`.

## Development

`docker compose up` (without the profile) starts only MySQL, Redis and Mailpit.
Run the backend from the IDE and the frontend with `npm run dev`.
