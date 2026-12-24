# Build stage, runs natively because the JAR is the same for every architecture
FROM --platform=$BUILDPLATFORM gradle:8.5-jdk21 AS builder

WORKDIR /app

# Copy Gradle files
COPY gradle gradle
COPY gradlew .
COPY gradlew.bat .
COPY settings.gradle.kts .
COPY gradle.properties .
COPY build.gradle.kts .
COPY gradle/libs.versions.toml gradle/libs.versions.toml

# Copy all source code
COPY core core
COPY bot bot
COPY feat feat

# Gradle 9 requires every included project's directory to exist; app/test modules aren't needed for the bot
RUN mkdir -p composeApp androidApp testSuite

# Build fat JAR
RUN ./gradlew :bot:discord:fatJar --no-daemon

# Runtime stage
FROM eclipse-temurin:21-jre-alpine

WORKDIR /app

# Copy the fat JAR from builder
COPY --from=builder /app/bot/discord/build/libs/discord-bot-all.jar /app/discord-bot.jar

# No RUN in this stage, it would need emulation when building for ARM
COPY res/discordConfig.json /app/res/discordConfig.json

# Run the bot
CMD ["java", "-Xms128m", "-Xmx350m", "-jar", "discord-bot.jar"]