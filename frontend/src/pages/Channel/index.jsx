import React, { useEffect, useState } from 'react';
import {
  ActionIcon,
  Button,
  Container,
  Group,
  Input,
  Modal,
  Select,
  Textarea,
  TextInput,
} from '@mantine/core';
import { DataTable } from 'mantine-datatable';
import dayjs from 'dayjs';
import { API, showError, showSuccess } from '../../helpers/index.js';
import { IconPlus, IconSearch, IconTrash } from '@tabler/icons-react';
import { useForm } from '@mantine/form';
import { useDisclosure } from '@mantine/hooks';
import { useTranslation } from 'react-i18next';

const Channel = () => {
  const { t } = useTranslation();
  const PAGE_SIZE = 10;
  const [page, setPage] = useState(1);
  const [records, setRecords] = useState([]);
  const [total, setTotal] = useState(0);
  const [keyword, setKeyword] = useState('');
  const [searchType, setSearchType] = useState('projectCode');
  const [opened, { open, close }] = useDisclosure(false);
  const [editingRecord, setEditingRecord] = useState(null);
  const [projectOptions, setProjectOptions] = useState([]);
  const [paramEntries, setParamEntries] = useState([{ key: '', value: '' }]);

  const fetchProjects = async () => {
    const res = await API.get('/api/project/all');
    const { code, data } = res.data;
    if (code === 200) {
      setProjectOptions(
        (data || []).map((p) => ({
          value: p.projectCode,
          label: `${p.projectCode} - ${p.projectName}`,
        }))
      );
    }
  };

  const fetchChannels = async () => {
    const query = { page, size: PAGE_SIZE };
    if (searchType === 'projectCode') {
      query.projectCode = keyword;
    } else {
      query.projectName = keyword;
    }
    const res = await API.post('/api/channel/list', query);
    const { code, msg, data } = res.data;
    if (code === 200) {
      setRecords(data.records);
      setTotal(data.total);
    } else {
      showError(msg);
    }
  };

  const handleDelete = async (id) => {
    const res = await API.delete(`/api/channel/${id}`);
    const { code, msg } = res.data;
    if (code === 200) {
      showSuccess(t('delete_success'));
      fetchChannels().then();
    } else {
      showError(msg);
    }
  };

  const handleSubmit = async (values) => {
    // Convert key-value entries to JSON string
    const paramsObj = {};
    paramEntries.forEach((entry) => {
      if (entry.key.trim()) {
        paramsObj[entry.key.trim()] = entry.value.trim();
      }
    });
    const payload = { ...values, params: Object.keys(paramsObj).length > 0 ? JSON.stringify(paramsObj) : '' };
    if (editingRecord) {
      payload.id = editingRecord.id;
      const res = await API.put('/api/channel/update', payload);
      const { code, msg } = res.data;
      if (code === 200) {
        close();
        form.reset();
        setEditingRecord(null);
        showSuccess(t('update_success'));
        fetchChannels().then();
      } else {
        showError(msg);
      }
    } else {
      const res = await API.post('/api/channel/add', payload);
      const { code, msg } = res.data;
      if (code === 200) {
        close();
        form.reset();
        showSuccess(t('add_success'));
        fetchChannels().then();
      } else {
        showError(msg);
      }
    }
  };

  const openEditModal = (record) => {
    setEditingRecord(record);
    // Parse params JSON string to key-value entries
    let entries = [{ key: '', value: '' }];
    if (record.params) {
      try {
        const obj = JSON.parse(record.params);
        entries = Object.entries(obj).map(([key, value]) => ({ key, value: String(value) }));
        if (entries.length === 0) entries = [{ key: '', value: '' }];
      } catch {
        entries = [{ key: '', value: '' }];
      }
    }
    setParamEntries(entries);
    form.setValues({
      projectCode: record.projectCode,
      code: record.code,
      name: record.name,
      description: record.description || '',
      packagePre: record.packagePre || '',
    });
    open();
  };

  const openAddModal = () => {
    setEditingRecord(null);
    form.reset();
    setParamEntries([{ key: '', value: '' }]);
    open();
  };

  const form = useForm({
    initialValues: {
      projectCode: '',
      code: '',
      name: '',
      description: '',
      packagePre: '',
    },
    validate: {
      projectCode: (value) => (!value ? t('project_code_required') : null),
      code: (value) => (!value ? t('channel_code_required') : null),
      name: (value) => (!value ? t('channel_name_required') : null),
      packagePre: (value) => (!value ? t('package_pre_required') : null),
    },
  });

  useEffect(() => {
    fetchProjects().then();
  }, []);

  useEffect(() => {
    fetchChannels().then();
  }, [page]);

  return (
    <Container size="lg" mt="lg">
      <Group mt="lg">
        <Input.Wrapper>
          <Input
            leftSection={<IconSearch size={16} />}
            placeholder={
              searchType === 'projectCode'
                ? t('enter_project_code')
                : t('enter_project_name')
            }
            name="keyword"
            value={keyword}
            onChange={(e) => setKeyword(e.target.value)}
            onKeyDown={(e) => {
              if (e.key === 'Enter') {
                setPage(1);
                fetchChannels().then();
              }
            }}
            style={{ width: 300 }}
          />
        </Input.Wrapper>
        <Button onClick={() => { setPage(1); fetchChannels().then(); }}>{t('search')}</Button>
        <Button onClick={openAddModal}>{t('new_channel')}</Button>
      </Group>
      <DataTable
        mt="md"
        verticalSpacing="sm"
        withTableBorder
        minHeight={250}
        records={records}
        columns={[
          {
            title: t('project_code'),
            accessor: 'projectCode',
          },
          {
            title: t('channel_code'),
            accessor: 'code',
          },
          {
            title: t('channel_name'),
            accessor: 'name',
          },
          {
            title: t('description'),
            accessor: 'description',
            render: (record) => record.description || '-',
          },
          {
            title: t('package_pre'),
            accessor: 'packagePre',
            render: (record) => record.packagePre || '-',
          },
          {
            title: t('params'),
            accessor: 'params',
            render: (record) => {
              if (!record.params) return '-';
              try {
                const obj = JSON.parse(record.params);
                return JSON.stringify(obj);
              } catch {
                return record.params;
              }
            },
          },
          {
            accessor: 'createTime',
            title: t('create_time'),
            render: ({ createTime }) => dayjs(createTime).format('YYYY-MM-DD HH:mm'),
          },
          {
            accessor: 'actions',
            title: t('actions'),
            textAlign: 'center',
            render: (record) => (
              <Group gap="sm" justify="center" wrap="nowrap">
                <Button
                  size="xs"
                  variant="outline"
                  onClick={() => openEditModal(record)}
                >
                  {t('edit')}
                </Button>
                <Button
                  size="xs"
                  variant="outline"
                  color="red"
                  onClick={() => handleDelete(record.id)}
                >
                  {t('delete')}
                </Button>
              </Group>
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
        onClose={() => { close(); setEditingRecord(null); form.reset(); }}
        title={editingRecord ? t('edit_channel') : t('add_new_channel')}
        centered
        size="lg"
      >
        <form onSubmit={form.onSubmit(handleSubmit)}>
          <Select
            mb="md"
            withAsterisk
            label={t('project_code')}
            name="projectCode"
            placeholder={t('pick_value')}
            data={projectOptions}
            searchable
            disabled={!!editingRecord}
            key={form.key('projectCode')}
            {...form.getInputProps('projectCode')}
            comboboxProps={{ withinPortal: true }}
            styles={{
              option: {
                '&[data-selected]': {
                  backgroundColor: 'var(--mantine-color-blue-1)',
                  fontWeight: 600,
                },
                '&[data-hovered]': {
                  backgroundColor: 'var(--mantine-color-blue-0)',
                },
                padding: '10px 12px',
                fontSize: '14px',
              },
            }}
          />
          <TextInput
            mb="md"
            withAsterisk
            label={t('channel_code')}
            name="code"
            placeholder={t('enter_channel_code')}
            disabled={!!editingRecord}
            key={form.key('code')}
            {...form.getInputProps('code')}
          />
          <TextInput
            mb="md"
            withAsterisk
            label={t('channel_name')}
            name="name"
            placeholder={t('enter_channel_name')}
            key={form.key('name')}
            {...form.getInputProps('name')}
          />
          <TextInput
            mb="md"
            withAsterisk
            label={t('package_pre')}
            name="packagePre"
            placeholder={t('enter_package_pre')}
            key={form.key('packagePre')}
            {...form.getInputProps('packagePre')}
          />
          <Textarea
            mb="md"
            label={t('description')}
            name="description"
            placeholder={t('enter_description')}
            key={form.key('description')}
            {...form.getInputProps('description')}
          />
          <div style={{ marginBottom: 16 }}>
            <Group justify="space-between" mb={8}>
              <span style={{ fontWeight: 500, fontSize: 14 }}>{t('params')}</span>
              <Button
                size="xs"
                variant="light"
                leftSection={<IconPlus size={14} />}
                onClick={() => setParamEntries([...paramEntries, { key: '', value: '' }])}
              >
                {t('add_param')}
              </Button>
            </Group>
            <div style={{ maxHeight: 168, overflowY: 'auto', paddingRight: 4 }}>
              {paramEntries.map((entry, index) => (
                <Group key={index} mb={8} grow gap="xs" wrap="nowrap">
                  <TextInput
                    placeholder={t('param_key')}
                    value={entry.key}
                    onChange={(e) => {
                      const newEntries = [...paramEntries];
                      newEntries[index] = { ...newEntries[index], key: e.target.value };
                      setParamEntries(newEntries);
                    }}
                    style={{ flex: 1 }}
                  />
                  <TextInput
                    placeholder={t('param_value')}
                    value={entry.value}
                    onChange={(e) => {
                      const newEntries = [...paramEntries];
                      newEntries[index] = { ...newEntries[index], value: e.target.value };
                      setParamEntries(newEntries);
                    }}
                    style={{ flex: 1 }}
                  />
                  <ActionIcon
                    variant="subtle"
                    color="red"
                    onClick={() => {
                      if (paramEntries.length > 1) {
                        setParamEntries(paramEntries.filter((_, i) => i !== index));
                      }
                    }}
                    disabled={paramEntries.length <= 1}
                  >
                    <IconTrash size={16} />
                  </ActionIcon>
                </Group>
              ))}
            </div>
          </div>
          <Group justify="flex-end" mt="md">
            <Button variant="default" onClick={() => { close(); setEditingRecord(null); form.reset(); }}>
              {t('cancel')}
            </Button>
            <Button type="submit">{t('submit')}</Button>
          </Group>
        </form>
      </Modal>
    </Container>
  );
};

export default Channel;
