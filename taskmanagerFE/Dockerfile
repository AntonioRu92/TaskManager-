FROM nginx:alpine

# Copy HTML file
COPY src/index.html /usr/share/nginx/html/index.html

# Copy CSS directory
COPY src/css/ /usr/share/nginx/html/css/
# La cartella JS non esiste, riga rimossa

# Copy server configuration
COPY default.conf /etc/nginx/conf.d/default.conf
EXPOSE 80
CMD ["nginx", "-g", "daemon off;"]
