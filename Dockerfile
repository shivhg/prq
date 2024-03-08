# Use OpenJDK for running the application
FROM openjdk:17

# Set the working directory in the Docker container
WORKDIR /app

# Copy the pre-built JAR file into the Docker image
# Replace 'your-application.jar' with the path to your actual JAR file
COPY target/*.jar app.jar

# Command to run the application
CMD ["java", "-jar", "app.jar"]