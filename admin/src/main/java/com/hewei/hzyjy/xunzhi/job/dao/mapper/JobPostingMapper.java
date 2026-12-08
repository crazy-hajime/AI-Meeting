package com.hewei.hzyjy.xunzhi.job.dao.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hewei.hzyjy.xunzhi.job.dao.entity.JobPostingDO;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 岗位信息Mapper
 */
public interface JobPostingMapper extends BaseMapper<JobPostingDO> {

    /**
     * 批量写入或更新岗位信息
     *
     * @param list 岗位列表
     * @return 受影响行数
     */
    int upsertBatch(@Param("list") List<JobPostingDO> list);
}
