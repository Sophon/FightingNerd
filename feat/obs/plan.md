# obs - daily report to Grafana

## Goal
Populate the Grafana dashboard with the daily report:
1. log panel - the report text
2. graph - green line = usage, red line = errors

## Decisions
- Loki only, no metrics backend; both panels come from the same log events
- events go through KotlinLogging → the bot's existing `LokiShipping`; obs has no HTTP code
- timestamp = time of logging (right after the UTC midnight rollover); accuracy isn't critical
- errors = count of the `failed` command; usage = sum of every other command
- line format kept simple, `key=value` pairs so `logfmt` can read them:
  `daily_report date=2026-12-22 usage=123 errors=4`
- the report text is a second log line, tagged `daily_report_text`

## Steps
1. obs `model` - `DailyUsage(date, usageList, errorCount)`
2. obs `inboundPorts` - `PublishDailyReportUseCase(dailyUsage)`
3. obs `app/service` - `PublishDailyReportService`: computes `usage` and `errors`, builds the metric line and the text
4. obs outbound port + adapter - `LogEventPort`, implemented with KotlinLogging
5. obs `obsModule` - bind the service and adapter
6. bot `adapter/outbound/obs/ObsAdapter` - `ObsPort` implementation; maps `UsageReport` → `DailyUsage`, turning `failed` into `errorCount`
7. bot `PostDailyReportService` - also calls `ObsPort.publishDailyReport`; Discord post and Grafana publish run independently
8. bot gradle + Koin - depend on `:feat:obs`, load `obsModule`
9. tests - obs service (usage/errors split, line format), bot `PostDailyReportService` (one sink failing doesn't stop the other)

## Grafana side
- log panel: `{project="fightingnerd"} |= "daily_report_text"`
- graph, green: `sum_over_time({project="fightingnerd"} |= "daily_report " | logfmt | unwrap usage [1d])`
- graph, red: same with `unwrap errors`
- open check: the appender's line prefix (level, logger, thread) must not break `logfmt`; if it does, switch to `| regexp`
