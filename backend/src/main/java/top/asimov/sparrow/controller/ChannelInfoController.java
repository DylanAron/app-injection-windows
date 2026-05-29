package top.asimov.sparrow.controller;

import cn.dev33.satoken.util.SaResult;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import top.asimov.sparrow.annotation.SaCheckRoleOrApiKey;
import top.asimov.sparrow.constant.Role;
import top.asimov.sparrow.model.ChannelInfo;
import top.asimov.sparrow.service.ChannelInfoService;

@RestController
@RequestMapping("/api/channel")
@SaCheckRoleOrApiKey(role = Role.USER)
public class ChannelInfoController {

    private final ChannelInfoService channelInfoService;

    @Autowired
    public ChannelInfoController(ChannelInfoService channelInfoService) {
        this.channelInfoService = channelInfoService;
    }

    @PostMapping("/list")
    public SaResult listChannels(@RequestBody ChannelQuery query) {
        Page<ChannelInfo> page = channelInfoService.listChannels(
                query.getProjectCode(),
                query.getProjectName(),
                query.getPage() != null ? query.getPage() : 1,
                query.getSize() != null ? query.getSize() : 10
        );
        return SaResult.data(page);
    }

    @PostMapping("/add")
    public SaResult addChannel(@RequestBody ChannelInfo channelInfo) {
        ChannelInfo created = channelInfoService.addChannel(channelInfo);
        return SaResult.data(created);
    }

    @PutMapping("/update")
    public SaResult updateChannel(@RequestBody ChannelInfo channelInfo) {
        ChannelInfo updated = channelInfoService.updateChannel(channelInfo);
        return SaResult.data(updated);
    }

    @DeleteMapping("/{id}")
    public SaResult deleteChannel(@PathVariable Long id) {
        channelInfoService.deleteChannel(id);
        return SaResult.ok();
    }

    @GetMapping("/{id}")
    public SaResult getChannel(@PathVariable Long id) {
        return SaResult.data(channelInfoService.getById(id));
    }

    public static class ChannelQuery {
        private String projectCode;
        private String projectName;
        private Integer page;
        private Integer size;

        public String getProjectCode() {
            return projectCode;
        }

        public void setProjectCode(String projectCode) {
            this.projectCode = projectCode;
        }

        public String getProjectName() {
            return projectName;
        }

        public void setProjectName(String projectName) {
            this.projectName = projectName;
        }

        public Integer getPage() {
            return page;
        }

        public void setPage(Integer page) {
            this.page = page;
        }

        public Integer getSize() {
            return size;
        }

        public void setSize(Integer size) {
            this.size = size;
        }
    }
}
