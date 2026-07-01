using Microsoft.EntityFrameworkCore;
using AiTradeApp.Api.Data;
using AiTradeApp.Api.DTOs;
using AiTradeApp.Api.Models;

namespace AiTradeApp.Api.Services;

public class TradeService : ITradeService
{
    private readonly AppDbContext _context;
    private readonly IMarketService _marketService;

    public TradeService(AppDbContext context, IMarketService marketService)
    {
        _context = context;
        _marketService = marketService;
    }

    public async Task<PortfolioSummaryDto> GetPortfolioAsync(Guid userId)
    {
        var openTrades = await _context.Trades
            .Where(t => t.UserId == userId && t.Status == "Open")
            .GroupBy(t => t.Symbol)
            .ToListAsync();

        var holdings = new List<HoldingDto>();
        decimal totalInvested = 0;

        foreach (var group in openTrades)
        {
            var symbol = group.Key;
            var qty = group.Sum(t => t.Quantity);
            var invested = group.Sum(t => t.EntryPrice * t.Quantity);
            var avgPrice = qty > 0 ? invested / qty : 0;

            var currentPrice = await GetCurrentPriceAsync(symbol);
            var currentValue = qty * currentPrice;
            var pnl = currentValue - invested;
            var pnlPercent = invested > 0 ? (pnl / invested) * 100 : 0;

            totalInvested += invested;

            holdings.Add(new HoldingDto
            {
                Symbol = symbol,
                Quantity = qty,
                AveragePrice = Math.Round(avgPrice, 8),
                CurrentPrice = currentPrice,
                Pnl = Math.Round(pnl, 2),
                PnlPercent = Math.Round(pnlPercent, 2),
                CurrentValue = Math.Round(currentValue, 2),
            });
        }

        var totalValue = holdings.Sum(h => h.CurrentValue);
        foreach (var h in holdings)
        {
            h.AllocationPercent = totalValue > 0
                ? Math.Round(h.CurrentValue / totalValue * 100, 1) : 0;
        }

        var totalPnl = totalValue - totalInvested;
        var totalPnlPercent = totalInvested > 0
            ? (totalPnl / totalInvested) * 100 : 0;

        return new PortfolioSummaryDto
        {
            TotalBalance = Math.Round(totalValue, 2),
            TotalPnl = Math.Round(totalPnl, 2),
            TotalPnlPercent = Math.Round(totalPnlPercent, 2),
            TotalInvested = Math.Round(totalInvested, 2),
            HoldingsCount = holdings.Count,
            Holdings = holdings,
        };
    }

    public async Task<List<TradeDto>> GetTradeHistoryAsync(
        Guid userId, string? symbol = null, string? status = null)
    {
        var query = _context.Trades.Where(t => t.UserId == userId);

        if (!string.IsNullOrWhiteSpace(symbol))
            query = query.Where(t => t.Symbol == symbol.ToUpper());
        if (!string.IsNullOrWhiteSpace(status))
            query = query.Where(t => t.Status == status);

        var trades = await query
            .OrderByDescending(t => t.EntryDate)
            .Select(t => new TradeDto
            {
                Id = t.Id,
                Symbol = t.Symbol,
                Side = t.Side,
                Quantity = t.Quantity,
                EntryPrice = t.EntryPrice,
                ExitPrice = t.ExitPrice,
                Total = t.Total,
                Fee = t.Fee,
                Pnl = t.Pnl,
                PnlPercent = t.PnlPercent,
                Status = t.Status,
                EntryDate = t.EntryDate,
                ExitDate = t.ExitDate,
                Notes = t.Notes,
            })
            .ToListAsync();

        return trades;
    }

    public async Task<TradeDto> AddTradeAsync(Guid userId, TradeCreateRequest request)
    {
        var trade = new Trade
        {
            UserId = userId,
            Symbol = request.Symbol.ToUpper(),
            Side = request.Side,
            Quantity = request.Quantity,
            EntryPrice = request.EntryPrice,
            ExitPrice = request.ExitPrice,
            Total = request.Quantity * request.EntryPrice,
            Fee = request.Fee,
            Status = request.ExitPrice.HasValue ? "Closed" : "Open",
            EntryDate = DateTime.UtcNow,
            ExitDate = request.ExitPrice.HasValue ? DateTime.UtcNow : null,
            Notes = request.Notes,
        };

        if (trade.Status == "Closed" && request.ExitPrice.HasValue)
        {
            trade.Pnl = (trade.ExitPrice - trade.EntryPrice) * trade.Quantity - trade.Fee;
            trade.PnlPercent = trade.EntryPrice > 0
                ? (trade.Pnl / (trade.EntryPrice * trade.Quantity)) * 100 : 0;
        }

        _context.Trades.Add(trade);
        await _context.SaveChangesAsync();

        return MapToDto(trade);
    }

    public async Task<bool> CloseTradeAsync(Guid tradeId, Guid userId, decimal exitPrice)
    {
        var trade = await _context.Trades
            .FirstOrDefaultAsync(t => t.Id == tradeId && t.UserId == userId);
        if (trade == null || trade.Status == "Closed") return false;

        trade.ExitPrice = exitPrice;
        trade.ExitDate = DateTime.UtcNow;
        trade.Status = "Closed";
        trade.Pnl = (exitPrice - trade.EntryPrice) * trade.Quantity - trade.Fee;
        trade.PnlPercent = trade.EntryPrice > 0
            ? (trade.Pnl / (trade.EntryPrice * trade.Quantity)) * 100 : 0;

        await _context.SaveChangesAsync();
        return true;
    }

    public async Task<TradeDto?> GetTradeAsync(Guid tradeId)
    {
        var trade = await _context.Trades.FindAsync(tradeId);
        return trade == null ? null : MapToDto(trade);
    }

    private async Task<decimal> GetCurrentPriceAsync(string symbol)
    {
        try
        {
            var detail = await _marketService.GetMarketDetailAsync(symbol, "1h", 1);
            return detail?.Price ?? 0;
        }
        catch { return 0; }
    }

    private static TradeDto MapToDto(Trade t) => new()
    {
        Id = t.Id,
        Symbol = t.Symbol,
        Side = t.Side,
        Quantity = t.Quantity,
        EntryPrice = t.EntryPrice,
        ExitPrice = t.ExitPrice,
        Total = t.Total,
        Fee = t.Fee,
        Pnl = t.Pnl,
        PnlPercent = t.PnlPercent,
        Status = t.Status,
        EntryDate = t.EntryDate,
        ExitDate = t.ExitDate,
        Notes = t.Notes,
    };
}
