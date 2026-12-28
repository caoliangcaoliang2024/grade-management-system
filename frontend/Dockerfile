# ============ 阶段一：Node 构建前端静态资源 ============
FROM node:22-alpine AS build
WORKDIR /build

COPY package*.json ./
RUN npm ci --no-audit --no-fund

COPY . .
RUN npm run build

# ============ 阶段二：Nginx 托管静态资源并反向代理 /api ============
FROM nginx:1.27-alpine

COPY nginx.conf /etc/nginx/conf.d/default.conf
COPY --from=build /build/dist /usr/share/nginx/html

EXPOSE 80

CMD ["nginx", "-g", "daemon off;"]