namespace AiTradeApp.Api.DTOs;

public class AiAnalysisRequest
{
    public string Symbol { get; set; } = string.Empty;
    public string Interval { get; set; } = "1h";
}

public class AiAnalysisResponse
{
    public bool Success { get; set; }
    public string Message { get; set; } = string.Empty;
    public string Symbol { get; set; } = string.Empty;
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
    public SignalDto? Signal { get; set; }
    public string? AiProvider { get; set; }
}

public class SignalDto
{
    public string Action { get; set; } = string.Empty;
    public int RiskScore { get; set; }
    public decimal ExpectedRr { get; set; }
    public string Strength { get; set; } = string.Empty;
}

public class SignalResponse
{
    public string Symbol { get; set; } = string.Empty;
    public List<SignalDto> Signals { get; set; } = new();
}
