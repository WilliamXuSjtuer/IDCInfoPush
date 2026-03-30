FROM node:18-alpine AS builder

WORKDIR /app

COPY idc-admin-ui/package.json ./

RUN npm install --registry=https://registry.npmmirror.com

COPY idc-admin-ui/ ./

RUN npm run build

FROM nginx:alpine

RUN apk add --no-cache tzdata && \
    cp /usr/share/zoneinfo/Asia/Shanghai /etc/localtime && \
    echo "Asia/Shanghai" > /etc/timezone

COPY docker/nginx.conf /etc/nginx/nginx.conf

COPY --from=builder /app/dist /usr/share/nginx/html

EXPOSE 80

CMD ["nginx", "-g", "daemon off;"]
