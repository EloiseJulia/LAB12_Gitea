# Build stage (use MCR base to avoid Docker Hub pull limits)
FROM mcr.microsoft.com/vscode/devcontainers/javascript-node:20 AS build
WORKDIR /app
COPY package.json package-lock.json ./
RUN npm ci
COPY . .
ARG VITE_API_BASE=""
ENV VITE_API_BASE=${VITE_API_BASE}
RUN npm run build

# Serve stage using node base to avoid pulling extra images
FROM mcr.microsoft.com/vscode/devcontainers/javascript-node:20 AS serve
WORKDIR /app
COPY --from=build /app/dist /app/dist
RUN npm install -g serve
EXPOSE 80
CMD ["serve","-s","/app/dist","-l","80"]
