# Use OpenJDK for running the application
FROM eclipse-temurin:17-jre

# Set the working directory in the Docker container
WORKDIR /app

# Copy the shaded JAR
COPY target/partisia-contract-decoder-4.119.0.jar app.jar

# Expose port 7002
EXPOSE 7002

# Command to run the application
CMD ["java", "-jar", "app.jar"]