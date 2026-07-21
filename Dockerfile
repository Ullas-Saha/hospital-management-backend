#FROM eclipse-temurin:21-alpine
#RUN mkdir /app
#COPY . /app
#WORKDIR /app
#RUN chmod +x /app/gradlew
#RUN mkdir -p /app/images
#RUN chmod -R 777 /app/images
#RUN ["/app/gradlew", "bootJar"]
#CMD ["java", "-jar", "/app/build/libs/hoshino-0.0.1-SNAPSHOT.jar"]
# ----- Stage 1: Build -----
FROM eclipse-temurin:21-alpine AS builder

# Install required packages
RUN apk add --no-cache bash

# Set environment variables for Gradle
ENV GRADLE_USER_HOME=/home/gradle/.gradle

# Create app directory
WORKDIR /app

# Copy Gradle wrapper and config files first (cache dependencies step)
COPY gradlew build.gradle settings.gradle gradle /app/

# Make the wrapper executable
RUN chmod +x ./gradlew

# Pre-download dependencies (this layer is cached unless these files change)
RUN ./gradlew dependencies --no-daemon || return 0

# Now copy the rest of the source code
COPY . /app

RUN chmod +x ./gradlew

# Build the bootJar
RUN ./gradlew bootJar --no-daemon

# ----- Stage 2: Runtime -----
FROM eclipse-temurin:21-alpine

WORKDIR /app

RUN mkdir -p /app/images/
RUN chmod 777 /app/images/

# Copy the bootJar from the builder stage
COPY --from=builder /app/build/libs/*.jar app.jar

# Run the application
CMD ["java", "-jar", "app.jar"]

