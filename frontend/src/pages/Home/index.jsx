import React, { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import {
  Alert,
  Card,
  Container,
  Group,
  SimpleGrid,
  Text,
  ThemeIcon,
  Title,
} from '@mantine/core';
import { marked } from 'marked';
import { IconBox, IconBuildingWarehouse, IconPackage } from '@tabler/icons-react';
import { API, showError } from '../../helpers';
import { useTranslation } from 'react-i18next';

const Home = () => {
  const { t } = useTranslation();
  const navigate = useNavigate();
  const [notice, setNotice] = useState('');

  const fetchNotice = async () => {
    const res = await API.get('/api/config/name?name=Notice');
    const { code, msg, data } = res.data;
    if (code === 200) {
      const content = marked.parse(data);
      setNotice(content);
    } else {
      showError(msg);
    }
  };

  useEffect(() => {
    fetchNotice().then();
  }, []);

  const modules = [
    {
      title: t('project_management'),
      description: t('project_management_desc'),
      icon: IconBox,
      color: 'blue',
      path: '/project',
    },
    {
      title: t('channel_management'),
      description: t('channel_management_desc'),
      icon: IconBuildingWarehouse,
      color: 'teal',
      path: '/channel',
    },
    {
      title: t('package_record'),
      description: t('package_management_desc'),
      icon: IconPackage,
      color: 'orange',
      path: '/package-record',
    },
  ];

  return (
    <Container size="lg" mt="lg">
      {notice ? (
        <Alert variant="light" color="blue" title={t('system_notice')} radius="md" mb="lg">
          <div dangerouslySetInnerHTML={{ __html: notice }} />
        </Alert>
      ) : null}

      <Title order={3} mb="lg">
        {t('feature_modules')}
      </Title>

      <SimpleGrid cols={{ base: 1, sm: 2, lg: 3 }}>
        {modules.map((module) => (
          <Card
            key={module.path}
            shadow="sm"
            padding="lg"
            radius="md"
            withBorder
            style={{ cursor: 'pointer', transition: 'transform 0.15s ease' }}
            onClick={() => navigate(module.path)}
            onMouseEnter={(e) => {
              e.currentTarget.style.transform = 'translateY(-4px)';
              e.currentTarget.style.boxShadow = 'var(--mantine-shadow-md)';
            }}
            onMouseLeave={(e) => {
              e.currentTarget.style.transform = 'translateY(0)';
              e.currentTarget.style.boxShadow = '';
            }}
          >
            <Group justify="space-between" mb="xs">
              <ThemeIcon variant="light" size="lg" radius="md" color={module.color}>
                <module.icon size={24} stroke={1.5} />
              </ThemeIcon>
            </Group>
            <Text fw={600} size="lg" mb={4}>
              {module.title}
            </Text>
            <Text size="sm" c="dimmed">
              {module.description}
            </Text>
          </Card>
        ))}
      </SimpleGrid>
    </Container>
  );
};

export default Home;
