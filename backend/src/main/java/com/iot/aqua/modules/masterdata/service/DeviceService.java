package com.iot.aqua.modules.masterdata.service;

import com.iot.aqua.common.api.PageResponse;
import com.iot.aqua.modules.masterdata.web.command.CreateDeviceCommand;
import com.iot.aqua.modules.masterdata.web.query.DeviceQuery;
import com.iot.aqua.modules.masterdata.web.view.DeviceView;
import java.util.List;

public interface DeviceService {

    List<DeviceView> listAll();

    PageResponse<DeviceView> page(DeviceQuery query);

    DeviceView getById(Long id);

    DeviceView create(CreateDeviceCommand command);
}
