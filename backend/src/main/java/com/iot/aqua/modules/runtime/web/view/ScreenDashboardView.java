package com.iot.aqua.modules.runtime.web.view;

import java.util.List;

public record ScreenDashboardView(
    ScreenSummaryView summary,
    List<ScreenAlertView> alerts,
    List<ScreenControlView> controls,
    List<ScreenMetricPointView> trend,
    List<ScreenTopologyNodeView> topology
) {
}
