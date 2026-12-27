# WeatherAPI setup for Remindo

Remindo uses WeatherAPI directly from the Android app. No Firebase service, cloud database, cloud function, or separate weather backend is used.

## Configure the API key

1. In the WeatherAPI dashboard, regenerate the key that was previously pasted into a chat. Treat that earlier key as compromised.
2. In the GitHub repository, open **Settings → Secrets and variables → Actions**.
3. Create a repository secret named `WEATHER_API_KEY` and paste the newly generated key into the secret value. Do not put the key in source files, issues, commits, screenshots, or chat messages.
4. Run the **Build Remindo Debug APK** workflow, or push a subsequent source change. The workflow checks that the secret exists and injects it into Gradle as a build-time value. The build intentionally stops if the secret is missing, rather than publishing an APK with a non-working weather feature.

For a local Gradle build, provide `WEATHER_API_KEY` as an environment variable before running the build. Never commit a local properties file containing the key.

## Request and cache policy

- One `forecast.json` request supplies current conditions, today's high/low, hourly forecast, rain probability, sunrise, and sunset.
- The app requests weather when the Weather screen loads or when the user explicitly refreshes it.
- A scheduled Weather Report requests weather only when its Android alarm fires.
- Responses are cached on the device for 15 minutes, keyed by normalized city and language. Concurrent requests in the same app process are serialized.
- If the network is unavailable, a cached response up to 60 minutes old may be used, staying within WeatherAPI’s current-conditions cache limit. Provider errors such as an invalid key are surfaced rather than silently treated as a network outage.
- There is no polling loop and no separate current-weather API call.
- The Weather screen credits WeatherAPI.com and displays the required general-information / safety disclaimer; the spoken report also identifies the data source and gives a short disclaimer.

## Security and cost trade-off

The API key is supplied through a GitHub Actions secret and is not stored in the repository. However, a key embedded in an Android APK can be extracted by a determined user. This direct-client design avoids backend hosting and Firebase costs, but it does **not** provide server-side secrecy. WeatherAPI\u2019s current terms require API keys to remain confidential and prohibit embedding them in client-side code without appropriate access controls. Therefore, this direct APK approach must be treated as a development / controlled-test configuration, not as a compliant public-release security design, unless WeatherAPI confirms an acceptable arrangement for this app. A backend proxy or provider-approved restriction is needed before distributing publicly. Monitor usage in the WeatherAPI dashboard and rotate the key if it is exposed.

Each uncached request consumes a WeatherAPI call. The 15-minute cache is local to each installation; it does not deduplicate requests across different users or devices. Review the current WeatherAPI plan and terms before public release.

## Provider replacement

The domain layer depends on `WeatherProvider`, not on WeatherAPI response classes. A future provider can implement that interface without changing the weather UI, local preferences, or Android alarm scheduling.
