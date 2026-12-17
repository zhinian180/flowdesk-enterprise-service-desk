package com.flowdesk.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.flowdesk.entity.TicketHistory;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface TicketHistoryMapper extends BaseMapper<TicketHistory> { }
