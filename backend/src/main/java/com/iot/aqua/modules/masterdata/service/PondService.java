package com.iot.aqua.modules.masterdata.service;

import com.iot.aqua.common.api.PageResponse;
import com.iot.aqua.modules.masterdata.web.command.CreatePondCommand;
import com.iot.aqua.modules.masterdata.web.query.PondQuery;
import com.iot.aqua.modules.masterdata.web.view.PondView;
import java.util.List;

public interface PondService {

    List<PondView> listAll();

    PageResponse<PondView> page(PondQuery query);

    PondView create(CreatePondCommand command);
}
