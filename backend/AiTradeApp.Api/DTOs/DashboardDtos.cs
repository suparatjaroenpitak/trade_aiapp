namespace AiTradeApp.Api.DTOs;

public class DashboardResponse
{
    public PortfolioSummary? Portfolio { get; set; }
    public List<MoverDto> TopMovers { get; set; } = new();
    public FearGreedDto? FearGreed { get; set; }
    public MarketSummaryDto? MarketSummary { get; set; }
    public List<NewsItemDto> News { get; set; } = new();
    public AiRecommendationDto? AiRecommendation { get; set; }
}

public class PortfolioSummary
{
    public decimal CurrentBalance { get; set; }
    public decimal TodayPnl { get; set; }
    public decimal TodayPnlPercent { get; set; }
    public decimal TotalPnl { get; set; }
    public decimal TotalPnlPercent { get; set; }
    public int HoldingsCount { get; set; }
}

public class MoverDto
{
    public string Symbol { get; set; } = string.Empty;
    public decimal Price { get; set; }
    public decimal ChangePercent { get; set; }
    public decimal Volume { get; set; }
    public bool IsPositive => ChangePercent >= 0;
}

public class FearGreedDto
{
    public int Value { get; set; }
    public string Classification { get; set; } = string.Empty;
    public DateTime UpdatedAt { get; set; }
}

public class MarketSummaryDto
{
    public decimal BtcDominance { get; set; }
    public decimal TotalMarketCap { get; set; }
    public decimal TotalVolume { get; set; }
}

public class NewsItemDto
{
    public string Title { get; set; } = string.Empty;
    public string Source { get; set; } = string.Empty;
    public string Url { get; set; } = string.Empty;
    public DateTime PublishedAt { get; set; }
    public string? Summary { get; set; }
}

public class AiRecommendationDto
{
    public string Action { get; set; } = string.Empty;
    public string Coin { get; set; } = string.Empty;
    public decimal Confidence { get; set; }
    public string Reason { get; set; } = string.Empty;
}
