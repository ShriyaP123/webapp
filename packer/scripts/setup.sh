#!/bin/bash

# Exit on any error
set -e

# Ensure running as root
if [ "$EEID" -ne 0 ]; then
    echo "Please run as root or with sudo"
    exit 1
fi

echo "=== Starting Application Setup ==="

# Configuration variables (matching your Spring Boot application.yml)
DB_NAME="${DB_NAME:-cloud_native_app}"
DB_USER="${DB_USER:-root}"
DB_PASSWORD="${DB_PASSWORD:-1608}"
APP_USER="${APP_USER:-csye6225}"
APP_GROUP="${APP_GROUP:-csye6225}"
APP_DIR="${APP_DIR:-/opt/csye6225}"
APP_PORT="${APP_PORT:-8080}"

# 1. Update package lists
echo "Updating package lists..."
apt-get update -y

# 2. Upgrade system packages
echo "Upgrading system packages..."
apt-get upgrade -y

# 3. Install required packages
echo "Installing required packages..."
export DEBIAN_FRONTEND=noninteractive

# Install MySQL Server
apt-get install -y mysql-server

# Install Java (OpenJDK 17 - adjust version based on your Spring Boot requirements)
apt-get install -y openjdk-17-jdk

# Install unzip (for extracting application files if needed)
apt-get install -y unzip

# 4. Start and enable MySQL
echo "Starting MySQL service..."
systemctl start mysql
systemctl enable mysql

# 5. Configure MySQL for Spring Boot application
echo "Configuring MySQL..."

# Set root password (if not already set)
mysql -e "ALTER USER 'root'@'localhost' IDENTIFIED WITH mysql_native_password BY '${DB_PASSWORD}';" 2>/dev/null || true

# Create database
mysql -u root -p${DB_PASSWORD} -e "CREATE DATABASE IF NOT EXISTS ${DB_NAME};"

# Set timezone to UTC (to match your Spring Boot config)
mysql -u root -p${DB_PASSWORD} -e "SET GLOBAL time_zone = '+00:00';"

# Grant necessary privileges to root user on the database
mysql -u root -p${DB_PASSWORD} -e "GRANT ALL PRIVILEGES ON ${DB_NAME}.* TO 'root'@'localhost';"
mysql -u root -p${DB_PASSWORD} -e "FLUSH PRIVILEGES;"

echo "Database '${DB_NAME}' configured successfully"

# 6. Create application Linux group
echo "Creating application group..."
groupadd -f ${APP_GROUP}

# 7. Create application user account
echo "Creating application user..."
useradd -r -g ${APP_GROUP} -s /usr/sbin/nologin -d ${APP_DIR} ${APP_USER} 2>/dev/null || true

# 8. Create application directory structure
echo "Setting up application directory..."
mkdir -p ${APP_DIR}
mkdir -p ${APP_DIR}/logs
mkdir -p ${APP_DIR}/config

# 9. Deploy application files
echo "Deploying application files..."

# If you have a JAR file (adjust path as needed)
# cp /path/to/your-application.jar ${APP_DIR}/application.jar

# Create placeholder for now
echo "Spring Boot application JAR goes here" > ${APP_DIR}/README.txt

# 10. Create application.properties or application.yml for runtime
echo "Creating application configuration..."
cat > ${APP_DIR}/config/application.yml << EOF
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/${DB_NAME}
    username: ${DB_USER}
    password: ${DB_PASSWORD}
    driver-class-name: com.mysql.cj.jdbc.Driver

  jpa:
    hibernate:
      ddl-auto: update
    properties:
      hibernate:
        dialect: org.hibernate.dialect.MySQLDialect
        jdbc:
          time_zone: UTC

  flyway:
    enabled: true
    locations: classpath:db/migration
    baseline-on-migrate: true

server:
  port: ${APP_PORT}

logging:
  file:
    name: ${APP_DIR}/logs/application.log
  level:
    root: INFO
EOF

# 11. Create systemd service file for Spring Boot application
echo "Creating systemd service..."
cat > /etc/systemd/system/csye6225.service << EOF
[Unit]
Description=CSYE6225 Cloud Native Application
After=network.target mysql.service
Requires=mysql.service

[Service]
Type=simple
User=${APP_USER}
Group=${APP_GROUP}
WorkingDirectory=${APP_DIR}

# Environment variables
Environment="DB_URL=jdbc:mysql://localhost:3306/${DB_NAME}"
Environment="DB_USERNAME=${DB_USER}"
Environment="DB_PASSWORD=${DB_PASSWORD}"
Environment="SERVER_PORT=${APP_PORT}"

# Java options
Environment="JAVA_OPTS=-Xms512m -Xmx1024m"

# Command to run (update JAR name as needed)
ExecStart=/usr/bin/java \$JAVA_OPTS -jar ${APP_DIR}/application.jar --spring.config.location=${APP_DIR}/config/application.yml

# Restart policy
Restart=always
RestartSec=10

# Logging
StandardOutput=journal
StandardError=journal
SyslogIdentifier=csye6225

[Install]
WantedBy=multi-user.target
EOF

# 12. Set file permissions
echo "Setting file permissions..."
chown -R ${APP_USER}:${APP_GROUP} ${APP_DIR}
chmod -R 755 ${APP_DIR}
chmod 644 ${APP_DIR}/config/application.yml

# Reload systemd to recognize new service
systemctl daemon-reload

# Note: Don't enable/start the service yet as the JAR file needs to be deployed first
echo "Service created but not started (JAR file needs to be deployed first)"

echo "=== Setup Complete ==="
echo "----------------------------------------"
echo "Database Configuration:"
echo "  Database Name: ${DB_NAME}"
echo "  Database User: ${DB_USER}"
echo "  Database Password: ${DB_PASSWORD}"
echo "  JDBC URL: jdbc:mysql://localhost:3306/${DB_NAME}"
echo ""
echo "Application Configuration:"
echo "  Application User: ${APP_USER}"
echo "  Application Group: ${APP_GROUP}"
echo "  Application Directory: ${APP_DIR}"
echo "  Application Port: ${APP_PORT}"
echo "  Java Version: $(java -version 2>&1 | head -n 1)"
echo ""
echo "Systemd Service:"
echo "  Service Name: csye6225.service"
echo "  Status: Created (not started)"
echo ""
echo "Next Steps:"
echo "  1. Copy your Spring Boot JAR to: ${APP_DIR}/application.jar"
echo "  2. Start the service: sudo systemctl start csye6225"
echo "  3. Enable on boot: sudo systemctl enable csye6225"
echo "  4. Check status: sudo systemctl status csye6225"
echo "  5. View logs: sudo journalctl -u csye6225 -f"
echo "----------------------------------------"