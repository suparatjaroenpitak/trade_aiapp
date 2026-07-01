using System.ComponentModel.DataAnnotations;

namespace AiTradeApp.Api.Models;

public class Trade
{
    [Key]
    public Guid Id { get; set; } = Guid.NewGuid();

    [Required]
    public Guid UserId { get; set; }

    [Required, MaxLength(20)]
    public string Symbol { get; set; } = string.Empty;

    [Required, MaxLength(10)]
    public string Side { get; set; } = string.Empty;

    public decimal Quantity { get; set; }
    public decimal EntryPrice { get; set; }
    public decimal? ExitPrice { get; set; }
    public decimal Total { get; set; }
    public decimal Fee { get; set; }
    public decimal? Pnl { get; set; }
    public decimal? PnlPercent { get; set; }

    [MaxLength(20)]
    public string Status { get; set; } = "Open";

    public DateTime EntryDate { get; set; } = DateTime.UtcNow;
    public DateTime? ExitDate { get; set; }

    [MaxLength(500)]
    public string? Notes { get; set; }

    public User User { get; set; } = null!;
}
