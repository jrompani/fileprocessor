package com.kinetic.filesprocessorkinetic.service;

import com.kinetic.filesprocessorkinetic.dto.*;

import java.util.List;
import java.util.UUID;

public interface ProcessService {
    StartProcessResponse start(StartProcessRequest request);
    ProcessStatusResponse status(UUID processId);
    StopProcessResponse stop(UUID processId);
    StopProcessResponse pause(UUID processId);
    StartProcessResponse resume(UUID processId);
    List<ProcessListResponse> list();
    ProcessResultsResponse results(UUID processId);
}
