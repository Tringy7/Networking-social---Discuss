FROM node:22-alpine AS build
WORKDIR /app
ARG VITE_API_URL
ARG VITE_GOOGLE_CLIENT_ID
ARG VITE_MINIO_ENDPOINT
ARG VITE_MINIO_BUCKET
COPY package*.json ./
RUN npm ci
COPY . .
RUN npm run build

FROM nginx:1.27-alpine
COPY nginx.conf /etc/nginx/conf.d/default.conf
COPY --from=build /app/dist /usr/share/nginx/html
EXPOSE 80
CMD ["nginx", "-g", "daemon off;"]
