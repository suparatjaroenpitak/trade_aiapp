using AiTradeApp.Api.DTOs;

namespace AiTradeApp.Api.Services;

public interface IAiService
{
    Task<AiAnalysisResponse> AnalyzeAsync(AiAnalysisRequest request);
}
