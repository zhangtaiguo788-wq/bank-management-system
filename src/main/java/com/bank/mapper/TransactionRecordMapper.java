package com.bank.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bank.entity.TransactionRecord;
import com.bank.vo.TransactionExportVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface TransactionRecordMapper extends BaseMapper<TransactionRecord> {

    List<TransactionExportVO> selectExportList(@Param("accountNo") String accountNo,
                                               @Param("startTime") LocalDateTime startTime,
                                               @Param("endTime") LocalDateTime endTime);
}
