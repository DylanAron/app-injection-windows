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
import top.asimov.sparrow.model.ProjectInfo;
import top.asimov.sparrow.service.ProjectInfoService;

import java.util.List;

@RestController
@RequestMapping("/api/project")
@SaCheckRoleOrApiKey(role = Role.USER)
public class ProjectInfoController {

    private final ProjectInfoService projectInfoService;

    @Autowired
    public ProjectInfoController(ProjectInfoService projectInfoService) {
        this.projectInfoService = projectInfoService;
    }

    @PostMapping("/list")
    public SaResult listProjects(@RequestBody ProjectQuery query) {
        Page<ProjectInfo> page = projectInfoService.listProjects(
                query.getProjectCode(),
                query.getProjectName(),
                query.getPage() != null ? query.getPage() : 1,
                query.getSize() != null ? query.getSize() : 10
        );
        return SaResult.data(page);
    }

    @GetMapping("/all")
    public SaResult listAllProjects() {
        List<ProjectInfo> list = projectInfoService.listAllProjects();
        return SaResult.data(list);
    }

    @PostMapping("/add")
    public SaResult addProject(@RequestBody ProjectInfo projectInfo) {
        ProjectInfo created = projectInfoService.addProject(projectInfo);
        return SaResult.data(created);
    }

    @PutMapping("/update")
    public SaResult updateProject(@RequestBody ProjectInfo projectInfo) {
        ProjectInfo updated = projectInfoService.updateProject(projectInfo);
        return SaResult.data(updated);
    }

    @DeleteMapping("/{id}")
    public SaResult deleteProject(@PathVariable Long id) {
        projectInfoService.deleteProject(id);
        return SaResult.ok();
    }

    @GetMapping("/{id}")
    public SaResult getProject(@PathVariable Long id) {
        return SaResult.data(projectInfoService.getById(id));
    }

    public static class ProjectQuery {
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
