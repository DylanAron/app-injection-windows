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
import top.asimov.sparrow.mapper.ProjectInfoMapper;
import top.asimov.sparrow.model.ProjectInfo;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
public class ProjectInfoService {

    private final ProjectInfoMapper projectInfoMapper;
    private final MessageSource messageSource;

    @Autowired
    public ProjectInfoService(ProjectInfoMapper projectInfoMapper, MessageSource messageSource) {
        this.projectInfoMapper = projectInfoMapper;
        this.messageSource = messageSource;
    }

    public Page<ProjectInfo> listProjects(String projectCode, String projectName, int page, int size) {
        QueryWrapper<ProjectInfo> queryWrapper = new QueryWrapper<>();
        if (StringUtils.hasText(projectCode)) {
            queryWrapper.like("project_code", projectCode);
        }
        if (StringUtils.hasText(projectName)) {
            queryWrapper.like("project_name", projectName);
        }
        queryWrapper.orderByDesc("create_time");
        return projectInfoMapper.selectPage(new Page<>(page, size), queryWrapper);
    }

    public List<ProjectInfo> listAllProjects() {
        QueryWrapper<ProjectInfo> queryWrapper = new QueryWrapper<>();
        queryWrapper.orderByDesc("create_time");
        return projectInfoMapper.selectList(queryWrapper);
    }

    public ProjectInfo addProject(ProjectInfo projectInfo) {
        if (!StringUtils.hasText(projectInfo.getProjectCode())) {
            throw new BusinessException(messageSource.getMessage("project.code.empty", null, LocaleContextHolder.getLocale()));
        }
        if (!StringUtils.hasText(projectInfo.getProjectName())) {
            throw new BusinessException(messageSource.getMessage("project.name.empty", null, LocaleContextHolder.getLocale()));
        }
        if (!StringUtils.hasText(projectInfo.getPackagePre())) {
            throw new BusinessException(messageSource.getMessage("project.package.pre.empty", null, LocaleContextHolder.getLocale()));
        }
        // Check uniqueness of project_code
        QueryWrapper<ProjectInfo> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("project_code", projectInfo.getProjectCode());
        if (projectInfoMapper.selectCount(queryWrapper) > 0) {
            throw new BusinessException(messageSource.getMessage("project.code.duplicate", null, LocaleContextHolder.getLocale()));
        }
        projectInfo.setCreateTime(LocalDateTime.now());
        projectInfoMapper.insert(projectInfo);
        return projectInfo;
    }

    public ProjectInfo updateProject(ProjectInfo projectInfo) {
        if (projectInfo.getId() == null) {
            throw new BusinessException(messageSource.getMessage("project.id.empty", null, LocaleContextHolder.getLocale()));
        }
        ProjectInfo existing = projectInfoMapper.selectById(projectInfo.getId());
        if (existing == null) {
            throw new BusinessException(messageSource.getMessage("project.not.found", null, LocaleContextHolder.getLocale()));
        }
        // If project_code changed, check uniqueness
        if (StringUtils.hasText(projectInfo.getProjectCode()) && !projectInfo.getProjectCode().equals(existing.getProjectCode())) {
            QueryWrapper<ProjectInfo> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("project_code", projectInfo.getProjectCode());
            if (projectInfoMapper.selectCount(queryWrapper) > 0) {
                throw new BusinessException(messageSource.getMessage("project.code.duplicate", null, LocaleContextHolder.getLocale()));
            }
        }
        projectInfoMapper.updateById(projectInfo);
        return projectInfoMapper.selectById(projectInfo.getId());
    }

    public void deleteProject(Long id) {
        projectInfoMapper.deleteById(id);
    }

    public ProjectInfo getById(Long id) {
        return projectInfoMapper.selectById(id);
    }
}
