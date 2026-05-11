FROM eclipse-temurin:17-jdk-jammy AS builder

# Install required Linux tools
RUN apt-get update && apt-get install -y --no-install-recommends \
    wget \
    unzip \
    ca-certificates \
    && rm -rf /var/lib/apt/lists/*

# Android SDK setup
ENV ANDROID_SDK_ROOT=/opt/android-sdk
ENV ANDROID_HOME=/opt/android-sdk
ENV PATH="${PATH}:${ANDROID_SDK_ROOT}/cmdline-tools/latest/bin:${ANDROID_SDK_ROOT}/platform-tools"

RUN mkdir -p ${ANDROID_SDK_ROOT}/cmdline-tools
WORKDIR /opt

# Install Android command line tools
RUN wget -q https://dl.google.com/android/repository/commandlinetools-linux-11076708_latest.zip -O cmdline-tools.zip \
    && unzip -q cmdline-tools.zip -d ${ANDROID_SDK_ROOT}/cmdline-tools \
    && mv ${ANDROID_SDK_ROOT}/cmdline-tools/cmdline-tools ${ANDROID_SDK_ROOT}/cmdline-tools/latest \
    && rm cmdline-tools.zip

# Accept licenses and install SDK components needed by this project
RUN yes | sdkmanager --licenses > /dev/null \
    && sdkmanager \
    "platform-tools" \
    "platforms;android-36" \
    "build-tools;36.0.0"

WORKDIR /workspace
COPY . .

# Build release APK
RUN chmod +x ./gradlew && ./gradlew clean assembleRelease --no-daemon

FROM python:3.12-slim

WORKDIR /srv

# Copy built APK from builder stage
COPY --from=builder /workspace/app/build/outputs/apk/release/app-release.apk /srv/app-release.apk

# Optional index page for quick browser access
RUN printf '%s\n' \
  '<!doctype html>' \
  '<html>' \
  '<head><meta charset="utf-8"><title>Nammamela APK</title></head>' \
  '<body>' \
  '<h1>Nammamela APK</h1>' \
  '<p><a href="/app-release.apk">Download app-release.apk</a></p>' \
  '</body>' \
  '</html>' > /srv/index.html

EXPOSE 8080

# Keep container running and serve files over TCP
CMD ["python", "-m", "http.server", "8080", "--bind", "0.0.0.0"]
