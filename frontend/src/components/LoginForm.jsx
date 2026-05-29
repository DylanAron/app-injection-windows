import React, { useContext, useEffect, useState } from 'react';
import { useNavigate, useSearchParams, useLocation } from 'react-router-dom';
import { UserContext } from '../context/User/UserContext.jsx';
import { API, showError } from '../helpers';
import logo from '../assets/sparrow.svg';
import {
  Anchor,
  Button,
  Checkbox,
  Container,
  Group,
  Image,
  Paper,
  PasswordInput,
  Stack,
  TextInput,
  Title,
} from '@mantine/core';
import { useForm } from '@mantine/form';
import { useTranslation } from 'react-i18next';

const LoginForm = () => {
  const [searchParams] = useSearchParams();
  const location = useLocation();
  const [, dispatch] = useContext(UserContext);
  const [loading, setLoading] = useState(false);
  const [enableRegister, setEnableRegister] = useState(false);
  const [enableForgetPassword, setEnableForgetPassword] = useState(false);
  const [rememberChecked, setRememberChecked] = useState(false);
  const navigate = useNavigate();
  const { t } = useTranslation();

  const loginForm = useForm({
    initialValues: {
      username: '',
      password: '',
    },
    validate: {
      username: (value) =>
        value.length >= 3 && value.length <= 20
          ? null
          : 'Username must be between 3 and 20 characters',
      password: (value) =>
        value.length >= 6 ? null : 'Password must be at least 6 characters long',
    },
  });

  useEffect(() => {
    // 加载配置
    getConfig("RegisterEnabled").then((data) => setEnableRegister(data === 'true'));
    getConfig("ForgetPasswordEnabled").then((data) => setEnableForgetPassword(data === 'true'));

    // 从后端 API 读取保存的用户名密码
    loadSavedCredentials();

    if (searchParams.get('expired')) {
      showError(t('not_logged_in_or_expired'));
    }
  }, []);

  const loadSavedCredentials = async () => {
    try {
      const res = await API.get('/api/admin/credentials');
      const { code, data } = res.data;
      if (code === 200 && data?.saved) {
        loginForm.setValues({ username: data.username, password: data.password });
        setRememberChecked(true);
      }
    } catch (e) {
      // 忽略错误，可能后端还没启动
    }
  };

  const login = async (values) => {
    setLoading(true);
    try {
      const res = await API.post('/api/auth/login', values);
      const { code, msg, data } = res.data;
      if (code !== 200) {
        showError(msg);
        setLoading(false);
        return;
      }

      dispatch({ type: 'login', payload: data });
      localStorage.setItem('user', JSON.stringify(data));

      // 保存或清除记住密码（通过后端 API 写入文件）
      if (rememberChecked) {
        await API.post('/api/admin/credentials', {
          action: 'save',
          username: values.username,
          password: values.password,
        });
      } else {
        await API.post('/api/admin/credentials', { action: 'clear' });
      }

      const from = location.state?.from || '/';
      navigate(from, { replace: true });
    } catch (e) {
      showError(e.message || '登录失败');
    }
    setLoading(false);
  };

  const handleForgerPassword = async () => {
    const res = await API.get('/api/public/config?name=ForgetPasswordEnabled');
    const { code, msg, data } = res.data;
    if (code !== 200) {
      showError(msg);
      return;
    }
    if (data === 'true') {
      navigate('/forget-password');
    } else {
      showError(t('forget_password_not_enabled'));
    }
  };

  const handleRegister = async () => {
    const res = await API.get('/api/public/config?name=RegisterEnabled');
    const { code, msg, data } = res.data;
    if (code !== 200) {
      showError(msg);
      return;
    }
    if (data === 'true') {
      navigate('/register');
    } else {
      showError(t('register_not_enabled'));
    }
  };

  const getConfig = async (name) => {
    try {
      const res = await API.get(`/api/public/config?name=${name}`);
      const { code, data } = res.data;
      if (code !== 200) {
        return null;
      }
      return data;
    } catch (e) {
      return null;
    }
  };

  return (
    <Container pt="150px" size="xs">
      <Group justify="center">
        <Image src={logo} w={60}></Image>
        <Title>{t('login')}</Title>
      </Group>
      <Paper p="xl" withBorder mt="md">
        <form onSubmit={loginForm.onSubmit(login)}>
          <Stack>
            <TextInput
              name="username"
              label={t('username')}
              placeholder={t('username_placeholder')}
              {...loginForm.getInputProps('username')}
            />
            <PasswordInput
              name="password"
              label={t('password')}
              placeholder={t('password_placeholder')}
              {...loginForm.getInputProps('password')}
            />
            <Checkbox
              label={t('remember_password')}
              checked={rememberChecked}
              onChange={(e) => setRememberChecked(e.currentTarget.checked)}
            />
            <Button
              type="submit"
              variant="gradient"
              loading={loading}
              gradient={{ from: 'blue', to: 'cyan', deg: 90 }}
            >
              {t('login')}
            </Button>
            <Group justify="space-between">
              {enableForgetPassword ?
              <Anchor onClick={handleForgerPassword} size="sm">
                {t('forgot_password')}
              </Anchor> : null}
              {enableRegister ?
              <Anchor onClick={handleRegister} size="sm">
                {t('register_account')}
              </Anchor> : null}
            </Group>
          </Stack>
        </form>
      </Paper>
    </Container>
  );
};

export default LoginForm;
