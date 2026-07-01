using AiTradeApp.Api.DTOs;

namespace AiTradeApp.Api.Services;

public interface IIndicatorService
{
    IndicatorDto Calculate(List<CandlestickDto> candles);
}

public class IndicatorService : IIndicatorService
{
    public IndicatorDto Calculate(List<CandlestickDto> candles)
    {
        if (candles.Count < 26) return new IndicatorDto();

        var closes = candles.Select(c => c.Close).ToList();
        var highs = candles.Select(c => c.High).ToList();
        var lows = candles.Select(c => c.Low).ToList();
        var times = candles.Select(c => c.Time).ToList();

        return new IndicatorDto
        {
            Ema7 = CalcEma(closes, times, 7),
            Ema25 = CalcEma(closes, times, 25),
            Sma7 = CalcSma(closes, times, 7),
            Sma25 = CalcSma(closes, times, 25),
            Macd = CalcMacd(closes, times),
            Rsi = CalcRsi(closes, times, 14),
            Bollinger = CalcBollinger(closes, highs, lows, times, 20),
        };
    }

    private static List<LinePoint> CalcEma(List<decimal> values, List<long> times, int period)
    {
        var result = new List<LinePoint>();
        if (values.Count < period) return result;

        var k = 2m / (period + 1);
        var ema = values.Take(period).Average();

        for (int i = period - 1; i < values.Count; i++)
        {
            ema = values[i] * k + ema * (1 - k);
            result.Add(new LinePoint { Time = times[i], Value = Math.Round(ema, 8) });
        }
        return result;
    }

    private static List<LinePoint> CalcSma(List<decimal> values, List<long> times, int period)
    {
        var result = new List<LinePoint>();
        if (values.Count < period) return result;

        for (int i = period - 1; i < values.Count; i++)
        {
            var sma = values.Skip(i - period + 1).Take(period).Average();
            result.Add(new LinePoint { Time = times[i], Value = Math.Round(sma, 8) });
        }
        return result;
    }

    private static MacdData CalcMacd(List<decimal> values, List<long> times)
    {
        var macdLine = new List<LinePoint>();
        var signalLine = new List<LinePoint>();
        var histogram = new List<HistogramPoint>();

        if (values.Count < 26) return new MacdData();

        var ema12 = CalcEmaFull(values, 12);
        var ema26 = CalcEmaFull(values, 26);

        var macdValues = new List<decimal>();
        for (int i = 0; i < Math.Min(ema12.Count, ema26.Count); i++)
        {
            var macdV = ema12[i] - ema26[i];
            macdValues.Add(macdV);
            var idx = values.Count - ema12.Count + i;
            if (idx >= 0 && idx < times.Count)
            {
                macdLine.Add(new LinePoint { Time = times[idx], Value = Math.Round(macdV, 8) });
            }
        }

        if (macdValues.Count >= 9)
        {
            var signal = CalcEmaFull(macdValues, 9);
            for (int i = 0; i < signal.Count; i++)
            {
                var idx = macdLine.Count - signal.Count + i;
                if (idx >= 0 && idx < macdLine.Count)
                {
                    signalLine.Add(new LinePoint
                    {
                        Time = macdLine[idx].Time,
                        Value = Math.Round(signal[i], 8),
                    });
                }
            }

            for (int i = 0; i < signalLine.Count; i++)
            {
                var macdV = macdLine[macdLine.Count - signalLine.Count + i].Value;
                histogram.Add(new HistogramPoint
                {
                    Time = signalLine[i].Time,
                    Value = Math.Round(macdV - signalLine[i].Value, 8),
                });
            }
        }

        return new MacdData
        {
            MacdLine = macdLine,
            SignalLine = signalLine,
            Histogram = histogram,
        };
    }

    private static List<decimal> CalcEmaFull(List<decimal> values, int period)
    {
        if (values.Count < period) return new();
        var k = 2m / (period + 1);
        var ema = values.Take(period).Average();
        var result = new List<decimal> { ema };
        for (int i = period; i < values.Count; i++)
        {
            ema = values[i] * k + ema * (1 - k);
            result.Add(ema);
        }
        return result;
    }

    private static List<LinePoint> CalcRsi(List<decimal> values, List<long> times, int period)
    {
        var result = new List<LinePoint>();
        if (values.Count < period + 1) return result;

        var gains = new List<decimal>();
        var losses = new List<decimal>();

        for (int i = 1; i < values.Count; i++)
        {
            var diff = values[i] - values[i - 1];
            gains.Add(diff > 0 ? diff : 0);
            losses.Add(diff < 0 ? -diff : 0);
        }

        var avgGain = gains.Take(period).Average();
        var avgLoss = losses.Take(period).Average();

        for (int i = period; i < gains.Count; i++)
        {
            avgGain = (avgGain * (period - 1) + gains[i]) / period;
            avgLoss = (avgLoss * (period - 1) + losses[i]) / period;

            var rs = avgLoss == 0 ? 100 : avgGain / avgLoss;
            var rsi = 100 - (100 / (1 + rs));
            result.Add(new LinePoint
            {
                Time = times[i + 1],
                Value = Math.Round(rsi, 2),
            });
        }

        return result;
    }

    private static BollingerData CalcBollinger(
        List<decimal> values, List<decimal> highs, List<decimal> lows,
        List<long> times, int period)
    {
        var upper = new List<LinePoint>();
        var middle = new List<LinePoint>();
        var lower = new List<LinePoint>();

        if (values.Count < period) return new BollingerData();

        var typicalPrices = new List<decimal>();
        for (int i = 0; i < values.Count; i++)
        {
            typicalPrices.Add((highs[i] + lows[i] + values[i]) / 3);
        }

        for (int i = period - 1; i < typicalPrices.Count; i++)
        {
            var window = typicalPrices.Skip(i - period + 1).Take(period).ToList();
            var mean = window.Average();
            var variance = window.Select(v => Math.Pow((double)(v - mean), 2)).Average();
            var stdDev = (decimal)Math.Sqrt(variance);

            var mid = new LinePoint { Time = times[i], Value = Math.Round(mean, 8) };
            middle.Add(mid);
            upper.Add(new LinePoint { Time = times[i], Value = Math.Round(mean + 2 * stdDev, 8) });
            lower.Add(new LinePoint { Time = times[i], Value = Math.Round(mean - 2 * stdDev, 8) });
        }

        return new BollingerData { Upper = upper, Middle = middle, Lower = lower };
    }
}
