package com.aaronhuang.medintel.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.List;

public record InteractionResponse(List<Result> results) {
  @JsonIgnoreProperties(ignoreUnknown = true)
  public record Result(String effect, String severity){}
}
