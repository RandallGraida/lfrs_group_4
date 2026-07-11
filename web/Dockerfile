FROM node:24-alpine AS builder
WORKDIR /app

COPY package*.json ./
RUN npm ci

COPY angular.json tsconfig*.json .postcssrc.json ./
COPY scripts ./scripts
COPY src ./src

ARG LFRS_API_BASE_URL=""
ENV LFRS_API_BASE_URL=${LFRS_API_BASE_URL}
ENV NG_BUILD_MAX_WORKERS=1

RUN npm run configure:prod-env
RUN npm run build -- --configuration production

FROM nginx:1.27-alpine
COPY nginx.conf /etc/nginx/conf.d/default.conf
COPY --from=builder /app/dist/lfrs-web/browser /usr/share/nginx/html

EXPOSE 8080

