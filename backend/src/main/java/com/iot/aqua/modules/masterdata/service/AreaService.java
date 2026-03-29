package com.iot.aqua.modules.masterdata.service;

import com.iot.aqua.common.api.PageResponse;
import com.iot.aqua.modules.masterdata.web.command.CreateAreaCommand;
import com.iot.aqua.modules.masterdata.web.query.AreaQuery;
import com.iot.aqua.modules.masterdata.web.view.AreaView;
import java.util.List;

public interface AreaService {

    List<AreaView> listAll();

    PageResponse<AreaView> page(AreaQuery query);

    AreaView create(CreateAreaCommand command);
}
