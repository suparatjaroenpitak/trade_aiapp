namespace AiTradeApp.Api.Models;

public class Portfolio
{
    public Guid Id { get; set; }
    public Guid UserId { get; set; }
    public string Symbol { get; set; } = string.Empty;
    public decimal Quantity { get; set; }
    public decimal AveragePrice { get; set; }
    public decimal CurrentPrice { get; set; }
    public decimal Pnl { get; set; }
    public decimal PnlPercent { get; set; }
    public decimal AllocationPercent { get; set; }
    public decimal CurrentValue => Quantity * CurrentPrice;
    public decimal InvestedValue => Quantity * AveragePrice;
}
