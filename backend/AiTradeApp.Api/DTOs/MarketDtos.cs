namespace AiTradeApp.Api.DTOs;

public class CoinDto
{
    public string Symbol { get; set; } = string.Empty;
    public string Name { get; set; } = string.Empty;
    public decimal Price { get; set; }
    public decimal PriceChangePercent { get; set; }
    public decimal High24h { get; set; }
    public decimal Low24h { get; set; }
    public decimal Volume24h { get; set; }
    public decimal MarketCap { get; set; }
    public bool IsPositive => PriceChangePercent >= 0;
}

public class MarketDetailDto
{
    public string Symbol { get; set; } = string.Empty;
    public string Name { get; set; } = string.Empty;
    public decimal Price { get; set; }
    public decimal PriceChangePercent { get; set; }
    public decimal High24h { get; set; }
    public decimal Low24h { get; set; }
    public decimal Volume24h { get; set; }
    public decimal MarketCap { get; set; }
    public List<CandlestickDto> Candles { get; set; } = new();
    public IndicatorDto? Indicators { get; set; }
}

public class CandlestickDto
{
    public long Time { get; set; }
    public decimal Open { get; set; }
    public decimal High { get; set; }
    public decimal Low { get; set; }
    public decimal Close { get; set; }
    public decimal Volume { get; set; }
}

public class IndicatorDto
{
    public List<LinePoint>? Ema7 { get; set; }
    public List<LinePoint>? Ema25 { get; set; }
    public List<LinePoint>? Sma7 { get; set; }
    public List<LinePoint>? Sma25 { get; set; }
    public MacdData? Macd { get; set; }
    public List<LinePoint>? Rsi { get; set; }
    public BollingerData? Bollinger { get; set; }
}

public class LinePoint
{
    public long Time { get; set; }
    public decimal Value { get; set; }
}

public class MacdData
{
    public List<LinePoint>? MacdLine { get; set; }
    public List<LinePoint>? SignalLine { get; set; }
    public List<HistogramPoint>? Histogram { get; set; }
}

public class HistogramPoint
{
    public long Time { get; set; }
    public decimal Value { get; set; }
    public bool IsPositive => Value >= 0;
}

public class BollingerData
{
    public List<LinePoint>? Upper { get; set; }
    public List<LinePoint>? Middle { get; set; }
    public List<LinePoint>? Lower { get; set; }
}

public class MarketSearchDto
{
    public string Query { get; set; } = string.Empty;
    public List<CoinDto> Results { get; set; } = new();
}
