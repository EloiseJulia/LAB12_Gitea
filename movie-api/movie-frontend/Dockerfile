
FROM node:16-alpine as build-stage

WORKDIR /app


COPY package*.json ./


RUN npm ci --silent


COPY . .


RUN npm run build


FROM nginx:alpine as production-stage


COPY nginx.conf /etc/nginx/nginx.conf


COPY --from=build-stage /app/dist /usr/share/nginx/html


EXPOSE 80


CMD ["nginx", "-g", "daemon off;"]