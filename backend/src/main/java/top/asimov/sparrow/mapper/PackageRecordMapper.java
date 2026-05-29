package top.asimov.sparrow.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import top.asimov.sparrow.model.PackageRecord;

@Mapper
public interface PackageRecordMapper extends BaseMapper<PackageRecord> {

    @Select("<script>" +
            "SELECT pr.*, pi.project_name, ci.name as channel_name " +
            "FROM package_record pr " +
            "LEFT JOIN project_info pi ON pr.project_code = pi.project_code " +
            "LEFT JOIN channel_info ci ON pr.channel_code = ci.code AND ci.project_code = pr.project_code " +
            "<where>" +
            "<if test='projectCode != null and projectCode != \"\"'>" +
            "pr.project_code LIKE CONCAT('%', #{projectCode}, '%')" +
            "</if>" +
            "<if test='version != null and version != \"\"'>" +
            "AND pr.version LIKE CONCAT('%', #{version}, '%')" +
            "</if>" +
            "<if test='channelCode != null and channelCode != \"\"'>" +
            "AND pr.channel_code LIKE CONCAT('%', #{channelCode}, '%')" +
            "</if>" +
            "</where>" +
            "ORDER BY pr.create_time DESC" +
            "</script>")
    Page<PackageRecord> selectPageWithJoin(Page<PackageRecord> page,
                                            @Param("projectCode") String projectCode,
                                            @Param("version") String version,
                                            @Param("channelCode") String channelCode);
}
