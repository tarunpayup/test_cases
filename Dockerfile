FROM eclipse-temurin:17-jdk-jammy

# Install required libs (AAPT2 + networking)
RUN apt-get update && apt-get install -y \
    wget unzip git curl ca-certificates \
    libstdc++6 libc6 \
    libx11-6 libxext6 libxrender1 libxtst6 \
    zlib1g \
    && update-ca-certificates \
    && rm -rf /var/lib/apt/lists/*

# Android SDK setup
ENV ANDROID_HOME=/opt/android-sdk
ENV PATH=$PATH:$ANDROID_HOME/cmdline-tools/latest/bin:$ANDROID_HOME/platform-tools

# Install Android command line tools
RUN mkdir -p $ANDROID_HOME/cmdline-tools && \
    cd $ANDROID_HOME/cmdline-tools && \
    wget https://dl.google.com/android/repository/commandlinetools-linux-9477386_latest.zip -O tools.zip && \
    unzip tools.zip && \
    mv cmdline-tools latest && \
    rm tools.zip

# Accept licenses + install SDK
RUN yes | sdkmanager --licenses

RUN sdkmanager \
    "platform-tools" \
    "platforms;android-33" \
    "build-tools;33.0.2"

# App setup
WORKDIR /app
COPY . /app
#copy the folder of app into the app under dockerfile inside the docker container



# Remove wrong SDK path if present
RUN rm -f local.properties

# Gradle wrapper
RUN chmod +x gradlew

# Run tests
CMD ["./gradlew", "testDebugUnitTest", "--no-daemon"]