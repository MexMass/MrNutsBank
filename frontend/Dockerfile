FROM dhi.io/node:24-alpine3.23-dev AS build
WORKDIR /app
COPY . .
RUN npm install
RUN npm run build

FROM dhi.io/nginx:1.30-alpine3.23 AS run
COPY --from=build /app/dist /usr/share/nginx/html
COPY --from=build /app/default.conf /etc/nginx/conf.d