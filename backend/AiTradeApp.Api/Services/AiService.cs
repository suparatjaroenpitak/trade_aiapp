using System.Text;
using System.Text.Json;
using AiTradeApp.Api.DTOs;

namespace AiTradeApp.Api.Services;

public class AiService : IAiService
{
    private readonly HttpClient _httpClient;
    private readonly IMarketService _marketService;
    private readonly ILogger<AiService> _logger;
    private readonly string _ollamaBaseUrl;
    private readonly string _ollamaModel;

    public AiService(
        IHttpClientFactory httpClientFactory,
        IMarketService marketService,
        ILogger<AiService> logger)
    {
        _httpClient = httpClientFactory.CreateClient("OllamaClient");
        _marketService = marketService;
        _logger = logger;

        _ollamaBaseUrl = Environment.GetEnvironmentVariable("OLLAMA_BASE_URL")
            ?? "http://localhost:11434";
        _ollamaModel = Environment.GetEnvironmentVariable("OLLAMA_MODEL")
            ?? "llama3.2:3b";
    }

    public async Task<AiAnalysisResponse> AnalyzeAsync(AiAnalysisRequest request)
    {
        try
        {
            var candles = await _marketService.GetKlinesAsync(
                request.Symbol, request.Interval, 100);

            if (candles.Count < 20)
            {
                return new AiAnalysisResponse
                {
                    Success = false,
                    Symbol = request.Symbol,
                    Message = "Insufficient price data for analysis",
                };
            }

            var prices = candles.Select(c => c.Close).ToList();
            var volumes = candles.Select(c => c.Volume).ToList();
            var priceStr = string.Join(", ", prices.TakeLast(30)
                .Select(p => p.ToString("F8")));
            var volStr = string.Join(", ", volumes.TakeLast(30)
                .Select(v => v.ToString("F0")));

            var high = candles.Max(c => c.High);
            var low = candles.Min(c => c.Low);
            var currentPrice = candles.Last().Close;

            var prompt = $@"You are a professional crypto trading analyst. Analyze {request.Symbol} and provide a trading analysis.

Current price: {currentPrice:F8}
24h High: {high:F8}
24h Low: {low:F8}

Recent 30 price closes (oldest to newest):
{priceStr}

Recent volumes:
{volStr}

Respond with ONLY valid JSON (no markdown, no explanation):
{{
  ""trend"": ""bullish/bearish/neutral"",
  ""momentum"": ""strong_bullish/bullish/neutral/bearish/strong_bearish"",
  ""support"": {low:F8},
  ""resistance"": {high:F8},
  ""riskAssessment"": ""low/medium/high"",
  ""entryPrice"": <suggested entry>,
  ""exitPrice"": <suggested exit>,
  ""takeProfit"": <take profit level>,
  ""stopLoss"": <stop loss level>,
  ""action"": ""strong_buy/buy/hold/sell/strong_sell"",
  ""riskScore"": <1-100>,
  ""expectedRR"": <expected risk/reward ratio>,
  ""confidence"": <1-100>,
  ""strength"": ""strong/moderate/weak"",
  ""reason"": ""brief explanation""
}}";

            var requestBody = new
            {
                model = _ollamaModel,
                prompt = prompt,
                stream = false,
                options = new { temperature = 0.3, max_tokens = 500 },
            };

            var jsonContent = new StringContent(
                JsonSerializer.Serialize(requestBody),
                Encoding.UTF8,
                "application/json");

            var response = await _httpClient.PostAsync(
                $"{_ollamaBaseUrl}/api/generate", jsonContent);

            response.EnsureSuccessStatusCode();
            var responseBody = await response.Content.ReadAsStringAsync();
            var ollamaResponse = JsonSerializer.Deserialize<OllamaResponse>(responseBody);

            if (ollamaResponse?.Response == null)
            {
                return new AiAnalysisResponse
                {
                    Success = false,
                    Symbol = request.Symbol,
                    Message = "Empty AI response",
                };
            }

            return ParseAiResponse(ollamaResponse.Response, request.Symbol, currentPrice);
        }
        catch (HttpRequestException ex)
        {
            _logger.LogWarning(ex, "Ollama not available at {Url}", _ollamaBaseUrl);
            return new AiAnalysisResponse
            {
                Success = false,
                Symbol = request.Symbol,
                Message = $"AI service unavailable (Ollama). Make sure Ollama is running at {_ollamaBaseUrl}",
            };
        }
        catch (Exception ex)
        {
            _logger.LogError(ex, "AI analysis failed for {Symbol}", request.Symbol);
            return new AiAnalysisResponse
            {
                Success = false,
                Symbol = request.Symbol,
                Message = $"Analysis failed: {ex.Message}",
            };
        }
    }

    private AiAnalysisResponse ParseAiResponse(
        string raw, string symbol, decimal currentPrice)
    {
        try
        {
            var json = ExtractJson(raw);
            var parsed = JsonSerializer.Deserialize<AiRawResponse>(json);
            if (parsed == null)
                throw new Exception("Failed to parse AI response");

            return new AiAnalysisResponse
            {
                Success = true,
                Symbol = symbol,
                Trend = parsed.Trend,
                Momentum = parsed.Momentum,
                Support = parsed.Support,
                Resistance = parsed.Resistance,
                RiskAssessment = parsed.RiskAssessment,
                EntryPrice = parsed.EntryPrice,
                ExitPrice = parsed.ExitPrice,
                TakeProfit = parsed.TakeProfit,
                StopLoss = parsed.StopLoss,
                Reason = parsed.Reason,
                Confidence = parsed.Confidence,
                AiProvider = $"Ollama ({_ollamaModel})",
                Signal = new SignalDto
                {
                    Action = parsed.Action ?? "hold",
                    RiskScore = parsed.RiskScore,
                    ExpectedRr = parsed.ExpectedRR,
                    Strength = parsed.Strength ?? "moderate",
                },
            };
        }
        catch (Exception ex)
        {
            _logger.LogWarning(ex, "Failed to parse AI response: {Raw}", raw);
            return new AiAnalysisResponse
            {
                Success = false,
                Symbol = symbol,
                Message = "Failed to parse AI response. The model may need a restart.",
            };
        }
    }

    private static string ExtractJson(string text)
    {
        var start = text.IndexOf('{');
        var end = text.LastIndexOf('}');
        if (start >= 0 && end > start)
            return text[start..(end + 1)];
        return text;
    }

    private class OllamaResponse
    {
        public string? Response { get; set; }
        public bool Done { get; set; }
    }

    private class AiRawResponse
    {
        public string? Trend { get; set; }
        public string? Momentum { get; set; }
        public decimal? Support { get; set; }
        public decimal? Resistance { get; set; }
        public string? RiskAssessment { get; set; }
        public decimal? EntryPrice { get; set; }
        public decimal? ExitPrice { get; set; }
        public decimal? TakeProfit { get; set; }
        public decimal? StopLoss { get; set; }
        public string? Reason { get; set; }
        public int Confidence { get; set; }
        public string? Action { get; set; }
        public int RiskScore { get; set; }
        public decimal ExpectedRR { get; set; }
        public string? Strength { get; set; }
    }
}
