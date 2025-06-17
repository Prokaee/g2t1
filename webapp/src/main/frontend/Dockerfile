FROM node:20-alpine

WORKDIR /app

# Create non-root user for security
RUN addgroup -g 1001 -S groovetrail && \
    adduser -S groovetrail -u 1001 -G groovetrail

# Copy package files first for better layer caching
COPY --chown=groovetrail:groovetrail package*.json ./

# Install dependencies as root, then switch to non-root user
RUN npm ci --only=production && \
    npm cache clean --force

# Copy only necessary application files
COPY --chown=groovetrail:groovetrail src/ ./src/
COPY --chown=groovetrail:groovetrail public/ ./public/
COPY --chown=groovetrail:groovetrail *.js ./
COPY --chown=groovetrail:groovetrail *.json ./
COPY --chown=groovetrail:groovetrail *.md ./

# Switch to non-root user
USER groovetrail

EXPOSE 3000

CMD ["npm", "start"]