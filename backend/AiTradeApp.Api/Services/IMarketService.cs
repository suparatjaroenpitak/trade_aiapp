using AiTradeApp.Api.DTOs;

namespace AiTradeApp.Api.Services;

public interface IMarketService
{
    Task<List<MoverDto>> GetTopMoversAsync(int limit = 10);
    Task<FearGreedDto> GetFearGreedAsync();
    Task<MarketSummaryDto> GetMarketSummaryAsync();
    Task<List<NewsItemDto>> GetLatestNewsAsync(int limit = 10);
    Task<AiRecommendationDto?> GetAiRecommendationAsync();
    Task<List<CoinDto>> GetCoinListAsync(int limit = 50);
    Task<MarketDetailDto?> GetMarketDetailAsync(string symbol, string interval = "1h", int limit = 100);
    Task<List<CandlestickDto>> GetKlinesAsync(string symbol, string interval = "1h", int limit = 100);
    Task<List<CoinDto>> SearchCoinsAsync(string query);
}
