import React, { useEffect, useState } from 'react';
import {
  ActionIcon,
  Accordion,
  Button,
  Checkbox,
  Container,
  FileInput,
  Group,
  Modal,
  MultiSelect,
  Select,
  Stack,
  Text,
  TextInput,
  Tooltip,
} from '@mantine/core';
import { DataTable } from 'mantine-datatable';
import dayjs from 'dayjs';
import { API, showError, showSuccess } from '../../helpers/index.js';
import { IconTool, IconDownload, IconSearch, IconTrash, IconPlus, IconFolderOpen } from '@tabler/icons-react';
import { useForm } from '@mantine/form';
import { useDisclosure } from '@mantine/hooks';
import { useTranslation } from 'react-i18next';

const PackageRecord = () => {
  const { t } = useTranslation();
  const PAGE_SIZE = 10;
  const [page, setPage] = useState(1);
  const [records, setRecords] = useState([]);
  const [total, setTotal] = useState(0);
  const [loading, setLoading] = useState(false);
  const [opened, { open, close }] = useDisclosure(false);
  const [buildLoading, setBuildLoading] = useState(false);

  const [projectOptions, setProjectOptions] = useState([]);
  const [channelOptions, setChannelOptions] = useState([]);
  const [allChannels, setAllChannels] = useState([]);
  const [selectAllChannels, setSelectAllChannels] = useState(false);
  const [channelParams, setChannelParams] = useState({});
  const [expandedChannels, setExpandedChannels] = useState([]);

  const [searchForm, setSearchForm] = useState({
    projectCode: '',
    version: '',
    channelCode: '',
  });

  const buildForm = useForm({
    initialValues: {
      apkFile: null,
      projectCode: '',
      version: '',
      channelCodes: [],
    },
    validate: {
      apkFile: (value) => (value ? null : t('apk_file_required')),
      projectCode: (value) => (value ? null : t('project_code_required')),
      version: (value) => (value ? null : t('version_required')),
      channelCodes: (value) => (value && value.length > 0 ? null : t('channel_code_required')),
    },
  });

  const fetchProjects = async () => {
    const res = await API.get('/api/project/all');
    const { code, data } = res.data;
    if (code === 200) {
      setProjectOptions(
        (data || []).map((p) => ({
          value: p.projectCode,
          label: `${p.projectCode} - ${p.projectName}`,
          projectName: p.projectName,
          packagePre: p.packagePre,
        }))
      );
    }
  };

  const fetchChannels = async () => {
    const res = await API.post('/api/channel/list', { page: 1, size: 1000 });
    const { code, data } = res.data;
    if (code === 200) {
      setAllChannels(data.records || []);
    }
  };

  const fetchRecords = async () => {
    setLoading(true);
    try {
      const res = await API.post('/api/package/list', {
        ...searchForm,
        page,
        size: PAGE_SIZE,
      });
      const { code, msg, data } = res.data;
      if (code === 200) {
        setRecords(data.records);
        setTotal(data.total);
      } else {
        showError(msg);
      }
    } finally {
      setLoading(false);
    }
  };

  const handleProjectChange = (value) => {
    buildForm.setFieldValue('projectCode', value);
    buildForm.setFieldValue('channelCodes', []);
    setSelectAllChannels(false);
    setChannelParams({});
    setExpandedChannels([]);
    const filteredChannels = allChannels.filter((c) => c.projectCode === value);
    setChannelOptions(
      filteredChannels.map((c) => ({
        value: c.code,
        label: `${c.code} - ${c.name}`,
        params: c.params,
      }))
    );
  };

  const handleSelectAllChannels = (checked) => {
    setSelectAllChannels(checked);
    if (checked) {
      const allCodes = channelOptions.map((c) => c.value);
      buildForm.setFieldValue('channelCodes', allCodes);
      initChannelParams(allCodes);
    } else {
      buildForm.setFieldValue('channelCodes', []);
      setChannelParams({});
      setExpandedChannels([]);
    }
  };

  const parseParams = (paramsStr) => {
    if (!paramsStr) return null;
    try {
      return JSON.parse(paramsStr);
    } catch {
      // Fix non-standard JSON like {appChannel: 2} -> {"appChannel": "2"}
      try {
        const fixed = paramsStr.replace(/(\w+)\s*:/g, '"$1":').replace(/'/g, '"');
        return JSON.parse(fixed);
      } catch {
        return null;
      }
    }
  };

  const initChannelParams = (codes) => {
    const newParams = {};
    codes.forEach((code) => {
      const channel = allChannels.find((c) => c.code === code);
      if (channel && channel.params) {
        const obj = parseParams(channel.params);
        if (obj && typeof obj === 'object') {
          newParams[code] = Object.entries(obj).map(([key, value]) => ({
            key,
            value: String(value),
          }));
          if (newParams[code].length === 0) {
            newParams[code] = [{ key: '', value: '' }];
          }
        } else {
          newParams[code] = [{ key: '', value: '' }];
        }
      } else {
        newParams[code] = [{ key: '', value: '' }];
      }
    });
    setChannelParams(newParams);
    if (codes.length > 0) {
      setExpandedChannels([codes[0]]);
    }
  };

  const handleChannelChange = (values) => {
    buildForm.setFieldValue('channelCodes', values);
    setSelectAllChannels(values.length === channelOptions.length && channelOptions.length > 0);
    const newParams = { ...channelParams };
    values.forEach((code) => {
      if (!newParams[code]) {
        const channel = allChannels.find((c) => c.code === code);
        if (channel && channel.params) {
          const obj = parseParams(channel.params);
          if (obj && typeof obj === 'object') {
            newParams[code] = Object.entries(obj).map(([key, value]) => ({
              key,
              value: String(value),
            }));
            if (newParams[code].length === 0) {
              newParams[code] = [{ key: '', value: '' }];
            }
          } else {
            newParams[code] = [{ key: '', value: '' }];
          }
        } else {
          newParams[code] = [{ key: '', value: '' }];
        }
      }
    });
    Object.keys(newParams).forEach((code) => {
      if (!values.includes(code)) {
        delete newParams[code];
      }
    });
    setChannelParams(newParams);
    if (values.length > 0 && expandedChannels.length === 0) {
      setExpandedChannels([values[0]]);
    }
  };

  const updateChannelParam = (channelCode, index, field, value) => {
    const newParams = { ...channelParams };
    newParams[channelCode] = [...newParams[channelCode]];
    newParams[channelCode][index] = { ...newParams[channelCode][index], [field]: value };
    setChannelParams(newParams);
  };

  const addChannelParam = (channelCode) => {
    const newParams = { ...channelParams };
    newParams[channelCode] = [...newParams[channelCode], { key: '', value: '' }];
    setChannelParams(newParams);
  };

  const removeChannelParam = (channelCode, index) => {
    if (channelParams[channelCode].length <= 1) return;
    const newParams = { ...channelParams };
    newParams[channelCode] = newParams[channelCode].filter((_, i) => i !== index);
    setChannelParams(newParams);
  };

  const convertParamsToBackend = () => {
    const result = {};
    Object.entries(channelParams).forEach(([channelCode, entries]) => {
      const paramsObj = {};
      entries.forEach((entry) => {
        if (entry.key.trim()) {
          paramsObj[entry.key.trim()] = entry.value.trim();
        }
      });
      if (Object.keys(paramsObj).length > 0) {
        result[channelCode] = JSON.stringify(paramsObj);
      }
    });
    return result;
  };

  const handleBuild = async (values) => {
    const { apkFile, projectCode, version, channelCodes } = values;
    if (!apkFile) {
      showError(t('apk_file_required'));
      return;
    }
    if (!channelCodes || channelCodes.length === 0) {
      showError(t('channel_code_required'));
      return;
    }

    const paramsMap = convertParamsToBackend();
    setBuildLoading(true);
    try {
      const formData = new FormData();
      formData.append('apkFile', apkFile);
      formData.append('projectCode', projectCode);
      formData.append('version', version);
      formData.append('channelCodes', channelCodes.join(','));
      // Send params as single JSON string instead of individual fields
      formData.append('paramsJson', JSON.stringify(paramsMap));

      const res = await API.post('/api/package/build', formData);
      const { code, msg, data } = res.data;
      if (code === 200) {
        showSuccess(`${t('build_success')} - ${data.successCount}/${data.totalCount} 成功`);
        close();
        buildForm.reset();
        setSelectAllChannels(false);
        setChannelParams({});
        setExpandedChannels([]);
        fetchRecords();
      } else {
        showError(msg);
      }
    } catch (error) {
      showError(error);
    } finally {
      setBuildLoading(false);
    }
  };

  const handleDelete = async (id) => {
    const res = await API.delete(`/api/package/${id}`);
    const { code, msg } = res.data;
    if (code === 200) {
      showSuccess(t('delete_success'));
      fetchRecords();
    } else {
      showError(msg);
    }
  };

  const handleOpenFile = async (fileName) => {
    try {
      const res = await API.get('/api/admin/storage-path');
      const { code, data } = res.data;
      if (code === 200 && data?.apkPath) {
        const fullPath = data.apkPath.replace(/\\/g, '/') + '/' + fileName;
        const openRes = await API.get('/api/admin/open-directory', { params: { path: fullPath, selectFile: 'true' } });
        const { code: openCode, msg } = openRes.data;
        if (openCode !== 200) {
          showError(msg);
        }
      }
    } catch (e) {
      showError(e.message);
    }
  };

  const openBuildModal = () => {
    buildForm.reset();
    setSelectAllChannels(false);
    setChannelParams({});
    setExpandedChannels([]);
    setChannelOptions([]);
    open();
  };

  useEffect(() => {
    fetchProjects();
    fetchChannels();
  }, []);

  useEffect(() => {
    fetchRecords();
  }, [page]);

  return (
    <Container size="xl" mt="lg">
      <Group mt="lg" mb="md">
        <TextInput
          placeholder={t('project_code')}
          value={searchForm.projectCode}
          onChange={(e) => setSearchForm({ ...searchForm, projectCode: e.target.value })}
          style={{ width: 150 }}
        />
        <TextInput
          placeholder={t('version')}
          value={searchForm.version}
          onChange={(e) => setSearchForm({ ...searchForm, version: e.target.value })}
          style={{ width: 120 }}
        />
        <TextInput
          placeholder={t('channel_code')}
          value={searchForm.channelCode}
          onChange={(e) => setSearchForm({ ...searchForm, channelCode: e.target.value })}
          style={{ width: 120 }}
        />
        <Button leftSection={<IconSearch size={16} />} onClick={fetchRecords}>
          {t('search')}
        </Button>
        <Button leftSection={<IconTool size={16} />} onClick={openBuildModal}>
          {t('build_package')}
        </Button>
      </Group>

      <DataTable
        mt="md"
        verticalSpacing="sm"
        withTableBorder
        minHeight={250}
        records={records}
        fetching={loading}
        columns={[
          { accessor: 'projectCode', title: t('project_code'), width: 120 },
          { accessor: 'projectName', title: t('project_name'), width: 150 },
          { accessor: 'version', title: t('version'), width: 100 },
          { accessor: 'channelCode', title: t('channel_code'), width: 120 },
          { accessor: 'channelName', title: t('channel_name'), width: 150 },
          {
            accessor: 'newUrl',
            title: t('new_url'),
            render: (record) => {
              // Extract file name from URL
              const fileName = record.newUrl.includes('?file=')
                ? decodeURIComponent(record.newUrl.split('?file=')[1])
                : record.newUrl;
              return (
                <Tooltip label={t('click_to_open_file')}>
                  <Button
                    variant="subtle"
                    size="xs"
                    color="blue"
                    leftSection={<IconFolderOpen size={14} />}
                    onClick={() => handleOpenFile(fileName)}
                    style={{ maxWidth: 280 }}
                  >
                    <Text size="xs" lineClamp={1} style={{ textAlign: 'left' }}>{fileName}</Text>
                  </Button>
                </Tooltip>
              );
            },
          },
          {
            accessor: 'createTime',
            title: t('create_time'),
            width: 160,
            render: ({ createTime }) => dayjs(createTime).format('YYYY-MM-DD HH:mm'),
          },
          {
            accessor: 'updateTime',
            title: t('update_time'),
            width: 160,
            render: ({ updateTime }) => (updateTime ? dayjs(updateTime).format('YYYY-MM-DD HH:mm') : '-'),
          },
          {
            accessor: 'actions',
            title: t('actions'),
            width: 80,
            textAlign: 'center',
            render: (record) => (
              <Button size="xs" variant="subtle" color="red" onClick={() => handleDelete(record.id)}>
                <IconTrash size={16} />
              </Button>
            ),
          },
        ]}
        totalRecords={total}
        recordsPerPage={PAGE_SIZE}
        page={page}
        onPageChange={setPage}
        paginationText={({ from, to, total }) => null}
      />

      <Modal
        opened={opened}
        onClose={close}
        title={t('build_package')}
        centered
        size="lg"
        styles={{ body: { maxHeight: '80vh', overflowY: 'auto' } }}
      >
        <form onSubmit={buildForm.onSubmit(handleBuild)}>
          <FileInput
            mb="md"
            withAsterisk
            label={t('apk_file')}
            placeholder={t('select_apk_file')}
            accept=".apk"
            key={buildForm.key('apkFile')}
            {...buildForm.getInputProps('apkFile')}
          />
          <Select
            mb="md"
            withAsterisk
            label={t('select_project')}
            placeholder={t('pick_value')}
            data={projectOptions}
            searchable
            value={buildForm.values.projectCode}
            onChange={handleProjectChange}
          />
          <TextInput
            mb="md"
            withAsterisk
            label={t('version')}
            placeholder={t('enter_version')}
            key={buildForm.key('version')}
            {...buildForm.getInputProps('version')}
          />
          <div style={{ marginBottom: 16 }}>
            <Group justify="space-between" mb={8}>
              <Text fw={500} size="sm">
                {t('select_channel')} <span style={{ color: 'var(--mantine-color-red-5)' }}>*</span>
              </Text>
              <Checkbox
                label={t('select_all_channels')}
                checked={selectAllChannels}
                onChange={(e) => handleSelectAllChannels(e.target.checked)}
                disabled={channelOptions.length === 0}
              />
            </Group>
            <MultiSelect
              placeholder={buildForm.values.projectCode ? t('pick_value') : t('select_project_first')}
              data={channelOptions}
              searchable
              disabled={!buildForm.values.projectCode}
              value={buildForm.values.channelCodes}
              onChange={handleChannelChange}
              styles={{
                pillsList: {
                  maxHeight: 120,
                  overflowY: 'auto',
                },
              }}
            />
          </div>

          {buildForm.values.channelCodes.length > 0 && (
            <div style={{ marginBottom: 16, maxHeight: 250, overflowY: 'auto' }}>
              <Text fw={500} size="sm" mb={8}>
                {t('params')}
              </Text>
              <Accordion value={expandedChannels} onChange={setExpandedChannels} multiple>
                {buildForm.values.channelCodes.map((channelCode) => {
                  const channel = channelOptions.find((c) => c.value === channelCode);
                  const channelLabel = channel ? channel.label : channelCode;
                  const params = channelParams[channelCode] || [{ key: '', value: '' }];

                  return (
                    <Accordion.Item key={channelCode} value={channelCode}>
                      <Accordion.Control>{channelLabel}</Accordion.Control>
                      <Accordion.Panel>
                        <Stack gap="xs">
                          {params.map((param, index) => (
                            <Group key={index} grow gap="xs" wrap="nowrap">
                              <TextInput
                                placeholder={t('param_key')}
                                value={param.key}
                                onChange={(e) => updateChannelParam(channelCode, index, 'key', e.target.value)}
                                style={{ flex: 1 }}
                              />
                              <TextInput
                                placeholder={t('param_value')}
                                value={param.value}
                                onChange={(e) => updateChannelParam(channelCode, index, 'value', e.target.value)}
                                style={{ flex: 1 }}
                              />
                              <ActionIcon
                                variant="subtle"
                                color="red"
                                onClick={() => removeChannelParam(channelCode, index)}
                                disabled={params.length <= 1}
                              >
                                <IconTrash size={16} />
                              </ActionIcon>
                            </Group>
                          ))}
                          <Button
                            variant="light"
                            size="xs"
                            leftSection={<IconPlus size={14} />}
                            onClick={() => addChannelParam(channelCode)}
                          >
                            {t('add_param')}
                          </Button>
                        </Stack>
                      </Accordion.Panel>
                    </Accordion.Item>
                  );
                })}
              </Accordion>
            </div>
          )}

          <Group justify="flex-end" mt="md">
            <Button variant="subtle" onClick={close}>
              {t('cancel')}
            </Button>
            <Button type="submit" loading={buildLoading}>
              {t('confirm_build')}
              {buildForm.values.channelCodes && buildForm.values.channelCodes.length > 0 && ` (${buildForm.values.channelCodes.length})`}
            </Button>
          </Group>
        </form>
      </Modal>
    </Container>
  );
};

export default PackageRecord;
