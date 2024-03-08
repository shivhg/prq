# Use Maven official image as the build environment
FROM maven:3.8.4-openjdk-17 as build

# Set the working directory in the Docker container
WORKDIR /app

# Copy the pom.xml file and source code
COPY pom.xml .
COPY src ./src

# Package the application
RUN mvn clean package -DskipTests

# Use OpenJDK for running the application
FROM openjdk:17

# Set the working directory in the Docker container
WORKDIR /app

# Copy the JAR file from the build stage
COPY --from=build /app/target/*.jar app.jar

# Command to run the application
CMD ["java", "-jar", "app.jar"]
