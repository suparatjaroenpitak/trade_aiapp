using AiTradeApp.Api.DTOs;

namespace AiTradeApp.Api.Services;

public interface ITradeService
{
    Task<PortfolioSummaryDto> GetPortfolioAsync(Guid userId);
    Task<List<TradeDto>> GetTradeHistoryAsync(Guid userId, string? symbol = null, string? status = null);
    Task<TradeDto> AddTradeAsync(Guid userId, TradeCreateRequest request);
    Task<bool> CloseTradeAsync(Guid tradeId, Guid userId, decimal exitPrice);
    Task<TradeDto?> GetTradeAsync(Guid tradeId);
}
