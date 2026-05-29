import React, { useEffect, useState } from 'react';
import {
  Button,
  Container,
  Group,
  Input,
  Modal,
  Textarea,
  TextInput,
} from '@mantine/core';
import { DataTable } from 'mantine-datatable';
import dayjs from 'dayjs';
import { API, showError, showSuccess } from '../../helpers/index.js';
import { IconSearch } from '@tabler/icons-react';
import { useForm } from '@mantine/form';
import { useDisclosure } from '@mantine/hooks';
import { useTranslation } from 'react-i18next';

const Project = () => {
  const { t } = useTranslation();
  const PAGE_SIZE = 10;
  const [page, setPage] = useState(1);
  const [records, setRecords] = useState([]);
  const [total, setTotal] = useState(0);
  const [keyword, setKeyword] = useState('');
  const [searchType, setSearchType] = useState('projectCode');
  const [opened, { open, close }] = useDisclosure(false);
  const [editingRecord, setEditingRecord] = useState(null);

  const fetchProjects = async () => {
    const query = {
      page,
      size: PAGE_SIZE,
    };
    if (searchType === 'projectCode') {
      query.projectCode = keyword;
    } else {
      query.projectName = keyword;
    }
    const res = await API.post('/api/project/list', query);
    const { code, msg, data } = res.data;
    if (code === 200) {
      setRecords(data.records);
      setTotal(data.total);
    } else {
      showError(msg);
    }
  };

  const handleDelete = async (id) => {
    const res = await API.delete(`/api/project/${id}`);
    const { code, msg } = res.data;
    if (code === 200) {
      showSuccess(t('delete_success'));
      fetchProjects().then();
    } else {
      showError(msg);
    }
  };

  const handleSubmit = async (values) => {
    if (editingRecord) {
      const res = await API.put('/api/project/update', { ...values, id: editingRecord.id });
      const { code, msg } = res.data;
      if (code === 200) {
        close();
        form.reset();
        setEditingRecord(null);
        showSuccess(t('update_success'));
        fetchProjects().then();
      } else {
        showError(msg);
      }
    } else {
      const res = await API.post('/api/project/add', values);
      const { code, msg } = res.data;
      if (code === 200) {
        close();
        form.reset();
        showSuccess(t('add_success'));
        fetchProjects().then();
      } else {
        showError(msg);
      }
    }
  };

  const openEditModal = (record) => {
    setEditingRecord(record);
    form.setValues({
      projectCode: record.projectCode,
      projectName: record.projectName,
      packagePre: record.packagePre || '',
      description: record.description || '',
    });
    open();
  };

  const openAddModal = () => {
    setEditingRecord(null);
    form.reset();
    open();
  };

  const form = useForm({
    initialValues: {
      projectCode: '',
      projectName: '',
      packagePre: '',
      description: '',
    },
    validate: {
      projectCode: (value) => (!value ? t('project_code_required') : null),
      projectName: (value) => (!value ? t('project_name_required') : null),
      packagePre: (value) => (!value ? t('package_pre_required') : null),
    },
  });

  useEffect(() => {
    fetchProjects().then();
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
                fetchProjects().then();
              }
            }}
            style={{ width: 300 }}
          />
        </Input.Wrapper>
        <Button onClick={() => { setPage(1); fetchProjects().then(); }}>{t('search')}</Button>
        <Button onClick={openAddModal}>{t('new_project')}</Button>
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
            title: t('project_name'),
            accessor: 'projectName',
          },
          {
            title: t('package_pre'),
            accessor: 'packagePre',
            render: (record) => record.packagePre || '-',
          },
          {
            title: t('description'),
            accessor: 'description',
            render: (record) => record.description || '-',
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
        title={editingRecord ? t('edit_project') : t('add_new_project')}
        centered
      >
        <form onSubmit={form.onSubmit(handleSubmit)}>
          <TextInput
            mb="md"
            withAsterisk
            label={t('project_code')}
            name="projectCode"
            placeholder={t('enter_project_code')}
            disabled={!!editingRecord}
            key={form.key('projectCode')}
            {...form.getInputProps('projectCode')}
          />
          <TextInput
            mb="md"
            withAsterisk
            label={t('project_name')}
            name="projectName"
            placeholder={t('enter_project_name')}
            key={form.key('projectName')}
            {...form.getInputProps('projectName')}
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

export default Project;
