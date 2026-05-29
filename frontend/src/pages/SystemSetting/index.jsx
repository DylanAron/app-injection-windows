import React, { useEffect, useState, useRef } from 'react';
import { API, showError, showSuccess } from '../../helpers/index.js';
import {
  ActionIcon,
  Button,
  Checkbox,
  Container,
  FileInput,
  Group,
  NumberInput,
  Paper,
  PasswordInput,
  Progress,
  Stack,
  Text,
  Textarea,
  TextInput,
  Title,
  Tooltip,
} from '@mantine/core';
import { IconFolder, IconFolderOpen } from '@tabler/icons-react';
import { useTranslation } from 'react-i18next';

const SystemSetting = () => {
  const { t } = useTranslation();
  let [inputs, setInputs] = useState({
    RegisterEnabled: false,
    EmailVerificationEnabled: false,
    ForgetPasswordEnabled: false,
    SMTPServer: '',
    SMTPPort: '',
    SMTPAccount: '',
    SMTPToken: '',
    Notice: '',
    About: '',
  });

  let [NoticeLoading, setNoticeLoading] = useState(false);
  let [SmtpLoading, setSmtpLoading] = useState(false);
  let [AboutLoading, setAboutLoading] = useState(false);
  let [ImportLoading, setImportLoading] = useState(false);
  let [ImportProgress, setImportProgress] = useState(0);
  let [ImportStatus, setImportStatus] = useState('');
  let [SqlFile, setSqlFile] = useState(null);
  let [apkPath, setApkPath] = useState('');
  let [apkPathLoading, setApkPathLoading] = useState(false);
  const fileInputRef = useRef(null);

  let publicConfig = ['RegisterEnabled', 'EmailVerificationEnabled', 'ForgetPasswordEnabled'];

  const getOptions = async () => {
    const res = await API.get('/api/config/all');
    const { code, msg, data } = res.data;
    if (code === 200) {
      let newInputs = { ...inputs };
      data.forEach((item) => {
        newInputs[item.name] = item.value;
      });
      setInputs(newInputs);
    } else {
      showError(msg);
    }
  };

  useEffect(() => {
    getOptions().then();
    loadStoragePath();
  }, []);

  const loadStoragePath = async () => {
    try {
      const res = await API.get('/api/admin/storage-path');
      const { code, data } = res.data;
      if (code === 200 && data) {
        setApkPath(data.apkPath || '');
      }
    } catch (e) {
      // ignore
    }
  };

  const saveStoragePath = async () => {
    if (!apkPath.trim()) {
      showError(t('storage_path_required'));
      return;
    }
    setApkPathLoading(true);
    try {
      const res = await API.post('/api/admin/storage-path', { apkPath: apkPath.trim() });
      const { code, msg } = res.data;
      if (code === 200) {
        showSuccess(t('storage_path_updated'));
      } else {
        showError(msg);
      }
    } catch (e) {
      showError(e.message);
    }
    setApkPathLoading(false);
  };

  const openDirectory = async (path) => {
    try {
      const res = await API.get('/api/admin/open-directory', { params: { path } });
      const { code, msg } = res.data;
      if (code !== 200) {
        showError(msg);
      }
    } catch (e) {
      showError(e.message);
    }
  };

  const selectDirectory = async () => {
    try {
      const res = await API.get('/api/admin/select-directory', {
        params: { defaultPath: apkPath || undefined }
      });
      const { code, data, msg } = res.data;
      if (code === 200 && data?.path) {
        setApkPath(data.path);
      } else if (code !== 200) {
        showError(msg || '选择目录失败');
      }
      // 如果是用户取消，不显示错误
    } catch (e) {
      showError('选择目录失败: ' + (e?.message || '未知错误'));
    }
  };

  const handleInputChange = async (e, { name, value }) => {
    if (name === 'Notice' || name === 'About' || name.startsWith('SMTP')) {
      setInputs((inputs) => ({ ...inputs, [name]: value }));
    } else {
      await updateOption(name, value);
    }
  };

  const setLoading = (name, loading) => {
    switch (name) {
      // case 'Notice':
      //   setNoticeLoading(loading);
      //   break;
      // case 'About':
      //   setAboutLoading(loading);
      //   break;
      case 'SMTP':
        setSmtpLoading(loading);
        break;
      default:
        break;
    }
  };

  const updateOption = async (name, value) => {
    setLoading(name, true);
    if (name.endsWith('Enabled')) {
      value = inputs[name] === 'true' ? 'false' : 'true';
    }
    const res = await API.post('/api/config/name', {
      name,
      value,
      isPublic: publicConfig.includes(name) ? 1 : 0,
    });
    const { code, msg } = res.data;
    if (code === 200) {
      setInputs((inputs) => ({ ...inputs, [name]: value }));
      showSuccess(t('config_updated'));
    } else {
      showError(msg);
    }
    setLoading(name, false);
  };

  const updateSMTPConfig = async () => {
    setSmtpLoading(true);
    const SMTPConfig = [
      { name: 'SMTPServer', value: inputs.SMTPServer },
      { name: 'SMTPPort', value: inputs.SMTPPort },
      { name: 'SMTPAccount', value: inputs.SMTPAccount },
      { name: 'SMTPToken', value: inputs.SMTPToken },
    ];
    const res = await API.post('/api/config/batch', SMTPConfig);
    const { code, msg } = res.data;
    if (code === 200) {
      showSuccess(t('smtp_config_updated'));
    } else {
      showError(msg);
    }
    setSmtpLoading(false);
  };

  const handleImportMySQL = async () => {
    if (!SqlFile) {
      showError('请选择 MySQL SQL 文件');
      return;
    }
    setImportLoading(true);
    setImportProgress(10);
    setImportStatus('正在读取文件...');

    try {
      const reader = new FileReader();
      reader.onload = async (e) => {
        const sqlContent = e.target.result;
        setImportProgress(30);
        setImportStatus('正在解析 SQL...');

        // Send to backend
        const res = await API.post('/api/admin/import-mysql', {
          sql: sqlContent
        });
        setImportProgress(100);
        setImportStatus('导入完成');

        const { code, msg, data } = res.data;
        if (code === 200) {
          showSuccess(`导入成功！共导入 ${data?.tables?.length || 0} 个表`);
          setSqlFile(null);
        } else {
          showError(msg || '导入失败');
        }
        setImportLoading(false);
      };
      reader.readAsText(SqlFile);
    } catch (error) {
      showError('导入失败: ' + error.message);
      setImportLoading(false);
    }
  };

  return (
    <Container size="lg" mt="lg">
      <Stack>
        {/* 渠道包存储设置 */}
        <Paper shadow="xs" p="md">
          <Stack>
            <Title order={4}>{t('storage_settings')}</Title>
            <Text size="sm" c="dimmed">{t('storage_settings_desc')}</Text>
            <Group>
              <TextInput
                style={{ flex: 1 }}
                value={apkPath}
                onChange={(e) => setApkPath(e.currentTarget.value)}
                placeholder={t('enter_storage_path')}
                rightSection={
                  <Tooltip label={t('select_directory')}>
                    <ActionIcon variant="subtle" color="gray" onClick={selectDirectory}>
                      <IconFolderOpen size={16} />
                    </ActionIcon>
                  </Tooltip>
                }
              />
              <Button onClick={saveStoragePath} loading={apkPathLoading}>
                {t('save')}
              </Button>
            </Group>
          </Stack>
        </Paper>
        <Paper shadow="xs" p="md">
          <Stack>
            <Title order={4}>MySQL 数据导入</Title>
            <Text size="sm" c="dimmed">
              从 MySQL 导出 SQL 文件并导入到当前 Sparrow 数据库中
            </Text>
            <FileInput
              ref={fileInputRef}
              label="选择 MySQL SQL 文件"
              placeholder="点击选择 .sql 文件"
              accept=".sql"
              value={SqlFile}
              onChange={setSqlFile}
              disabled={ImportLoading}
            />
            {ImportLoading && (
              <Stack gap="xs">
                <Progress value={ImportProgress} size="sm" />
                <Text size="sm" c="blue">{ImportStatus}</Text>
              </Stack>
            )}
            <Group justify="flex-end">
              <Button
                onClick={handleImportMySQL}
                loading={ImportLoading}
                disabled={!SqlFile}
                color="blue"
              >
                开始导入
              </Button>
            </Group>
          </Stack>
        </Paper>
      </Stack>
    </Container>
  );
};

export default SystemSetting;
