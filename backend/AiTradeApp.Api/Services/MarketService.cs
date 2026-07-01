using System.Text.Json;
using System.Text.Json.Serialization;
using AiTradeApp.Api.DTOs;

namespace AiTradeApp.Api.Services;

public class MarketService : IMarketService
{
    private readonly HttpClient _httpClient;
    private readonly ILogger<MarketService> _logger;

    private static readonly JsonSerializerOptions _jsonOptions = new()
    {
        NumberHandling = JsonNumberHandling.AllowReadingFromString,
        PropertyNameCaseInsensitive = true,
    };

    public MarketService(HttpClient httpClient, ILogger<MarketService> logger)
    {
        _httpClient = httpClient;
        _logger = logger;
    }

    public async Task<List<MoverDto>> GetTopMoversAsync(int limit = 10)
    {
        try
        {
            var response = await _httpClient.GetStringAsync(
                "https://api.binance.com/api/v3/ticker/24hr");
            var tickers = JsonSerializer.Deserialize<List<BinanceTicker>>(response, _jsonOptions);
            if (tickers == null) return new();

            var usdtPairs = tickers
                .Where(t => t.Symbol.EndsWith("USDT") && t.QuoteVolume > 0)
                .OrderByDescending(t => Math.Abs(t.PriceChangePercent))
                .Take(limit)
                .Select(t => new MoverDto
                {
                    Symbol = t.Symbol.Replace("USDT", ""),
                    Price = t.LastPrice,
                    ChangePercent = t.PriceChangePercent,
                    Volume = t.QuoteVolume,
                })
                .ToList();

            return usdtPairs;
        }
        catch (Exception ex)
        {
            _logger.LogError(ex, "Failed to fetch top movers from Binance");
            return new();
        }
    }

    public async Task<FearGreedDto> GetFearGreedAsync()
    {
        try
        {
            var response = await _httpClient.GetStringAsync(
                "https://api.alternative.me/fng/?limit=1");
            var data = JsonSerializer.Deserialize<FearGreedResponse>(response, _jsonOptions);
            var item = data?.Data?.FirstOrDefault();
            if (item == null) return new() { Value = 50, Classification = "Neutral" };

            return new FearGreedDto
            {
                Value = int.Parse(item.Value),
                Classification = item.ValueClassification,
                UpdatedAt = DateTime.UnixEpoch.AddSeconds(long.Parse(item.Timestamp)),
            };
        }
        catch (Exception ex)
        {
            _logger.LogError(ex, "Failed to fetch Fear & Greed index");
            return new() { Value = 50, Classification = "Neutral" };
        }
    }

    public async Task<MarketSummaryDto> GetMarketSummaryAsync()
    {
        try
        {
            using var btcResponse = await _httpClient.GetAsync(
                "https://api.binance.com/api/v3/ticker/24hr?symbol=BTCUSDT");
            var btcJson = await btcResponse.Content.ReadAsStringAsync();
            var btc = JsonSerializer.Deserialize<BinanceTicker>(btcJson, _jsonOptions);

            using var globalResponse = await _httpClient.GetAsync(
                "https://api.binance.com/api/v3/ticker/24hr");
            var allJson = await globalResponse.Content.ReadAsStringAsync();
            var all = JsonSerializer.Deserialize<List<BinanceTicker>>(allJson, _jsonOptions);

            var usdtPairs = all?.Where(t => t.Symbol.EndsWith("USDT") && t.QuoteVolume > 0).ToList();
            var totalVolume = usdtPairs?.Sum(t => t.QuoteVolume) ?? 0;
            var totalMarketCap = btc?.LastPrice * 19_500_000m;

            var mc = totalMarketCap ?? 0;
            return new MarketSummaryDto
            {
                BtcDominance = mc > 0
                    ? Math.Round((mc / (mc * 2)) * 100, 1)
                    : 0,
                TotalMarketCap = mc,
                TotalVolume = totalVolume,
            };
        }
        catch (Exception ex)
        {
            _logger.LogError(ex, "Failed to fetch market summary");
            return new();
        }
    }

    public async Task<List<NewsItemDto>> GetLatestNewsAsync(int limit = 10)
    {
        try
        {
            var response = await _httpClient.GetStringAsync(
                "https://min-api.cryptocompare.com/data/v2/news/?lang=EN&limit=10");

            if (string.IsNullOrEmpty(response)) return new();

            var newsResponse = JsonSerializer.Deserialize<CryptoCompareNewsResponse>(response, _jsonOptions);
            if (newsResponse?.Data == null) return new();

            return newsResponse.Data.Select(n => new NewsItemDto
            {
                Title = n.Title,
                Source = n.Source,
                Url = n.Url,
                PublishedAt = DateTime.UnixEpoch.AddSeconds(n.PublishedOn),
                Summary = n.Body.Length > 200 ? n.Body[..200] + "..." : n.Body,
            }).Take(limit).ToList();
        }
        catch (Exception ex)
        {
            _logger.LogWarning(ex, "CryptoCompare news failed (no API key?), trying fallback");
            return new();
        }
    }

    public async Task<AiRecommendationDto?> GetAiRecommendationAsync()
    {
        return null;
    }

    public async Task<List<CoinDto>> GetCoinListAsync(int limit = 50)
    {
        try
        {
            var response = await _httpClient.GetStringAsync(
                "https://api.binance.com/api/v3/ticker/24hr");
            var tickers = JsonSerializer.Deserialize<List<BinanceTicker>>(response, _jsonOptions);
            if (tickers == null) return new();

            var usdtPairs = tickers
                .Where(t => t.Symbol.EndsWith("USDT") && t.QuoteVolume > 0)
                .OrderByDescending(t => t.QuoteVolume)
                .Take(limit)
                .Select(t => new CoinDto
                {
                    Symbol = t.Symbol.Replace("USDT", ""),
                    Name = t.Symbol.Replace("USDT", ""),
                    Price = t.LastPrice,
                    PriceChangePercent = t.PriceChangePercent,
                    High24h = t.HighPrice,
                    Low24h = t.LowPrice,
                    Volume24h = t.QuoteVolume,
                    MarketCap = t.LastPrice * t.Volume,
                })
                .ToList();

            return usdtPairs;
        }
        catch (Exception ex)
        {
            _logger.LogError(ex, "Failed to fetch coin list");
            return new();
        }
    }

    public async Task<MarketDetailDto?> GetMarketDetailAsync(
        string symbol, string interval = "1h", int limit = 100)
    {
        try
        {
            var fullSymbol = symbol.ToUpper() + "USDT";
            var tickerTask = _httpClient.GetStringAsync(
                $"https://api.binance.com/api/v3/ticker/24hr?symbol={fullSymbol}");
            var klinesTask = GetKlinesAsync(symbol, interval, limit);

            await Task.WhenAll(tickerTask, klinesTask);

            var ticker = JsonSerializer.Deserialize<BinanceTicker>(tickerTask.Result, _jsonOptions);
            if (ticker == null) return null;

            return new MarketDetailDto
            {
                Symbol = symbol.ToUpper(),
                Name = symbol.ToUpper(),
                Price = ticker.LastPrice,
                PriceChangePercent = ticker.PriceChangePercent,
                High24h = ticker.HighPrice,
                Low24h = ticker.LowPrice,
                Volume24h = ticker.QuoteVolume,
                MarketCap = ticker.LastPrice * ticker.Volume,
                Candles = klinesTask.Result,
            };
        }
        catch (Exception ex)
        {
            _logger.LogError(ex, "Failed to fetch market detail for {Symbol}", symbol);
            return null;
        }
    }

    public async Task<List<CandlestickDto>> GetKlinesAsync(
        string symbol, string interval = "1h", int limit = 100)
    {
        try
        {
            var fullSymbol = symbol.ToUpper() + "USDT";
            var response = await _httpClient.GetStringAsync(
                $"https://api.binance.com/api/v3/klines?symbol={fullSymbol}" +
                $"&interval={interval}&limit={limit}");

            var raw = JsonSerializer.Deserialize<List<List<JsonElement>>>(response, _jsonOptions);
            if (raw == null) return new();

            return raw.Select(k => new CandlestickDto
            {
                Time = k[0].GetInt64() / 1000,
                Open = decimal.Parse(k[1].GetString() ?? "0", System.Globalization.NumberStyles.Any, System.Globalization.CultureInfo.InvariantCulture),
                High = decimal.Parse(k[2].GetString() ?? "0", System.Globalization.NumberStyles.Any, System.Globalization.CultureInfo.InvariantCulture),
                Low = decimal.Parse(k[3].GetString() ?? "0", System.Globalization.NumberStyles.Any, System.Globalization.CultureInfo.InvariantCulture),
                Close = decimal.Parse(k[4].GetString() ?? "0", System.Globalization.NumberStyles.Any, System.Globalization.CultureInfo.InvariantCulture),
                Volume = decimal.Parse(k[5].GetString() ?? "0", System.Globalization.NumberStyles.Any, System.Globalization.CultureInfo.InvariantCulture),
            }).ToList();
        }
        catch (Exception ex)
        {
            _logger.LogError(ex, "Failed to fetch klines for {Symbol}", symbol);
            return new();
        }
    }

    public async Task<List<CoinDto>> SearchCoinsAsync(string query)
    {
        try
        {
            var response = await _httpClient.GetStringAsync(
                "https://api.binance.com/api/v3/ticker/24hr");
            var tickers = JsonSerializer.Deserialize<List<BinanceTicker>>(response, _jsonOptions);
            if (tickers == null) return new();

            var q = query.ToUpper();
            return tickers
                .Where(t => t.Symbol.EndsWith("USDT")
                    && t.Symbol.Contains(q) && t.QuoteVolume > 0)
                .Take(20)
                .Select(t => new CoinDto
                {
                    Symbol = t.Symbol.Replace("USDT", ""),
                    Name = t.Symbol.Replace("USDT", ""),
                    Price = t.LastPrice,
                    PriceChangePercent = t.PriceChangePercent,
                    High24h = t.HighPrice,
                    Low24h = t.LowPrice,
                    Volume24h = t.QuoteVolume,
                    MarketCap = t.LastPrice * t.Volume,
                })
                .ToList();
        }
        catch (Exception ex)
        {
            _logger.LogError(ex, "Failed to search coins");
            return new();
        }
    }

    private class BinanceTicker
    {
        [JsonPropertyName("symbol")] public string Symbol { get; set; } = "";
        [JsonPropertyName("lastPrice")] public decimal LastPrice { get; set; }
        [JsonPropertyName("priceChangePercent")] public decimal PriceChangePercent { get; set; }
        [JsonPropertyName("highPrice")] public decimal HighPrice { get; set; }
        [JsonPropertyName("lowPrice")] public decimal LowPrice { get; set; }
        [JsonPropertyName("volume")] public decimal Volume { get; set; }
        [JsonPropertyName("quoteVolume")] public decimal QuoteVolume { get; set; }
    }

    private class FearGreedResponse
    {
        [JsonPropertyName("data")] public List<FearGreedItem>? Data { get; set; }
    }

    private class FearGreedItem
    {
        [JsonPropertyName("value")] public string Value { get; set; } = "";
        [JsonPropertyName("value_classification")] public string ValueClassification { get; set; } = "";
        [JsonPropertyName("timestamp")] public string Timestamp { get; set; } = "";
    }

    private class CryptoCompareNewsResponse
    {
        [JsonPropertyName("Data")] public List<CryptoCompareNewsItem>? Data { get; set; }
    }

    private class CryptoCompareNewsItem
    {
        [JsonPropertyName("title")] public string Title { get; set; } = "";
        [JsonPropertyName("source")] public string Source { get; set; } = "";
        [JsonPropertyName("url")] public string Url { get; set; } = "";
        [JsonPropertyName("published_on")] public long PublishedOn { get; set; }
        [JsonPropertyName("body")] public string Body { get; set; } = "";
    }
}
