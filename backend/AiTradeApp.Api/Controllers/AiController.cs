using Microsoft.AspNetCore.Mvc;
using AiTradeApp.Api.DTOs;
using AiTradeApp.Api.Services;

namespace AiTradeApp.Api.Controllers;

[ApiController]
[Route("api/ai")]
public class AiController : ControllerBase
{
    private readonly IAiService _aiService;

    public AiController(IAiService aiService)
    {
        _aiService = aiService;
    }

    [HttpPost("analyze")]
    public async Task<ActionResult<AiAnalysisResponse>> Analyze([FromBody] AiAnalysisRequest request)
    {
        if (string.IsNullOrWhiteSpace(request.Symbol))
            return BadRequest(new AiAnalysisResponse
            {
                Success = false,
                Message = "Symbol is required",
            });

        var result = await _aiService.AnalyzeAsync(request);
        if (!result.Success)
            return BadRequest(result);
        return Ok(result);
    }
}
