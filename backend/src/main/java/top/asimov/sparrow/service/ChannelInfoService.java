package top.asimov.sparrow.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import top.asimov.sparrow.exception.BusinessException;
import top.asimov.sparrow.mapper.ChannelInfoMapper;
import top.asimov.sparrow.mapper.ProjectInfoMapper;
import top.asimov.sparrow.model.ChannelInfo;
import top.asimov.sparrow.model.ProjectInfo;

import java.time.LocalDateTime;

@Slf4j
@Service
public class ChannelInfoService {

    private final ChannelInfoMapper channelInfoMapper;
    private final ProjectInfoMapper projectInfoMapper;
    private final MessageSource messageSource;

    @Autowired
    public ChannelInfoService(ChannelInfoMapper channelInfoMapper, ProjectInfoMapper projectInfoMapper, MessageSource messageSource) {
        this.channelInfoMapper = channelInfoMapper;
        this.projectInfoMapper = projectInfoMapper;
        this.messageSource = messageSource;
    }

    public Page<ChannelInfo> listChannels(String projectCode, String projectName, int page, int size) {
        QueryWrapper<ChannelInfo> queryWrapper = new QueryWrapper<>();
        if (StringUtils.hasText(projectCode)) {
            queryWrapper.like("project_code", projectCode);
        }
        // If projectName is provided, find matching project codes first
        if (StringUtils.hasText(projectName)) {
            QueryWrapper<ProjectInfo> projectQueryWrapper = new QueryWrapper<>();
            projectQueryWrapper.like("project_name", projectName);
            java.util.List<ProjectInfo> projects = projectInfoMapper.selectList(projectQueryWrapper);
            if (projects.isEmpty()) {
                // No matching projects, return empty page
                return new Page<>(page, size);
            }
            java.util.List<String> projectCodes = projects.stream().map(ProjectInfo::getProjectCode).toList();
            queryWrapper.in("project_code", projectCodes);
        }
        queryWrapper.orderByDesc("create_time");
        return channelInfoMapper.selectPage(new Page<>(page, size), queryWrapper);
    }

    public ChannelInfo addChannel(ChannelInfo channelInfo) {
        if (!StringUtils.hasText(channelInfo.getProjectCode())) {
            throw new BusinessException(messageSource.getMessage("channel.project.empty", null, LocaleContextHolder.getLocale()));
        }
        if (!StringUtils.hasText(channelInfo.getCode())) {
            throw new BusinessException(messageSource.getMessage("channel.code.empty", null, LocaleContextHolder.getLocale()));
        }
        if (!StringUtils.hasText(channelInfo.getName())) {
            throw new BusinessException(messageSource.getMessage("channel.name.empty", null, LocaleContextHolder.getLocale()));
        }
        if (!StringUtils.hasText(channelInfo.getPackagePre())) {
            throw new BusinessException(messageSource.getMessage("channel.package.pre.empty", null, LocaleContextHolder.getLocale()));
        }
        // Verify project exists
        QueryWrapper<ProjectInfo> projectQueryWrapper = new QueryWrapper<>();
        projectQueryWrapper.eq("project_code", channelInfo.getProjectCode());
        if (projectInfoMapper.selectCount(projectQueryWrapper) == 0) {
            throw new BusinessException(messageSource.getMessage("channel.project.not.found", null, LocaleContextHolder.getLocale()));
        }
        // Check uniqueness of (project_code, code)
        QueryWrapper<ChannelInfo> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("project_code", channelInfo.getProjectCode());
        queryWrapper.eq("code", channelInfo.getCode());
        if (channelInfoMapper.selectCount(queryWrapper) > 0) {
            throw new BusinessException(messageSource.getMessage("channel.code.duplicate", null, LocaleContextHolder.getLocale()));
        }
        channelInfo.setCreateTime(LocalDateTime.now());
        channelInfoMapper.insert(channelInfo);
        return channelInfo;
    }

    public ChannelInfo updateChannel(ChannelInfo channelInfo) {
        if (channelInfo.getId() == null) {
            throw new BusinessException(messageSource.getMessage("channel.id.empty", null, LocaleContextHolder.getLocale()));
        }
        ChannelInfo existing = channelInfoMapper.selectById(channelInfo.getId());
        if (existing == null) {
            throw new BusinessException(messageSource.getMessage("channel.not.found", null, LocaleContextHolder.getLocale()));
        }
        // If project_code or code changed, check uniqueness
        String newProjectCode = StringUtils.hasText(channelInfo.getProjectCode()) ? channelInfo.getProjectCode() : existing.getProjectCode();
        String newCode = StringUtils.hasText(channelInfo.getCode()) ? channelInfo.getCode() : existing.getCode();
        if (!newProjectCode.equals(existing.getProjectCode()) || !newCode.equals(existing.getCode())) {
            QueryWrapper<ChannelInfo> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("project_code", newProjectCode);
            queryWrapper.eq("code", newCode);
            if (channelInfoMapper.selectCount(queryWrapper) > 0) {
                throw new BusinessException(messageSource.getMessage("channel.code.duplicate", null, LocaleContextHolder.getLocale()));
            }
        }
        channelInfoMapper.updateById(channelInfo);
        return channelInfoMapper.selectById(channelInfo.getId());
    }

    public void deleteChannel(Long id) {
        channelInfoMapper.deleteById(id);
    }

    public ChannelInfo getById(Long id) {
        return channelInfoMapper.selectById(id);
    }
}
