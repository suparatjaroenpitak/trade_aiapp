namespace AiTradeApp.Api.DTOs;

public class PortfolioSummaryDto
{
    public decimal TotalBalance { get; set; }
    public decimal TotalPnl { get; set; }
    public decimal TotalPnlPercent { get; set; }
    public decimal TotalInvested { get; set; }
    public int HoldingsCount { get; set; }
    public List<HoldingDto> Holdings { get; set; } = new();
}

public class HoldingDto
{
    public string Symbol { get; set; } = string.Empty;
    public decimal Quantity { get; set; }
    public decimal AveragePrice { get; set; }
    public decimal CurrentPrice { get; set; }
    public decimal Pnl { get; set; }
    public decimal PnlPercent { get; set; }
    public decimal AllocationPercent { get; set; }
    public decimal CurrentValue { get; set; }
}

public class TradeDto
{
    public Guid Id { get; set; }
    public string Symbol { get; set; } = string.Empty;
    public string Side { get; set; } = string.Empty;
    public decimal Quantity { get; set; }
    public decimal EntryPrice { get; set; }
    public decimal? ExitPrice { get; set; }
    public decimal Total { get; set; }
    public decimal Fee { get; set; }
    public decimal? Pnl { get; set; }
    public decimal? PnlPercent { get; set; }
    public string Status { get; set; } = string.Empty;
    public DateTime EntryDate { get; set; }
    public DateTime? ExitDate { get; set; }
    public string? Notes { get; set; }
}

public class TradeCreateRequest
{
    public string Symbol { get; set; } = string.Empty;
    public string Side { get; set; } = string.Empty;
    public decimal Quantity { get; set; }
    public decimal EntryPrice { get; set; }
    public decimal? ExitPrice { get; set; }
    public decimal Fee { get; set; }
    public string? Notes { get; set; }
}
