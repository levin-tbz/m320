# Train Delay Checker (D3)

A command-line application that fetches departure data for a given station from the Swiss public transport API (`transport.opendata.ch`), validates user input, supports an optional time offset from the current real time, and filters connections by delay threshold.

## Architecture

- **Input Layer (`input.InputReader`, `input.InvalidInputException`)**: Collects and validates user input (`station`, `limit`, `maxDelayMinutes`, `timeOffsetMinutes`) and throws `InvalidInputException` when constraints fail.
- **Service / API Layer (`service.TransportApiClient`, `service.StationboardJsonParser`, `service.TransportApiException`)**: Sends HTTP requests to the external transport API (including the calculated `datetime` when a time offset is chosen) and maps JSON responses into `Departure` objects.
- **Logic Layer (`logic.DelayFilterService`)**: Filters out departures that exceed the maximum allowed delay, calculates summary statistics into a `DelayReport`, and keeps domain rules separate from I/O and HTTP details.
- **Output Layer (`output.ResultPrinter`)**: Formats and displays the `DelayReport` and error messages to the console.
- **Models (`model.SearchRequest`, `model.Departure`, `model.DelayReport`)**: Immutable data records passed between layers.
- **Entry Point (`app.Main`, `app.App`)**: `Main` wires dependencies and starts `App`, which coordinates the workflow.

## Delegation & Object Communication

`App` does not perform HTTP calls, input validation, JSON parsing, filtering, or formatting directly. Instead, it delegates each task to a specialized collaborator object and passes typed values/objects between them (`SearchRequest` into `TransportApiClient`, `List<Departure>` into `DelayFilterService`, and `DelayReport` into `ResultPrinter`). `TransportApiClient` further delegates JSON parsing to `StationboardJsonParser`.
