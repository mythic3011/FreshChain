import { Alert, Button, Group, Paper, PasswordInput, Stack, Text, TextInput } from "@mantine/core";
import { useEffect, useMemo, useState } from "react";
import { useNavigate } from "react-router-dom";
import { toUserErrorMessage, USER_ERROR_COPY } from "@shared/errors";
import { resolveRoleDefaultPath } from "@shared/routing";
import { authAdapter, type AuthProvider } from "./adapter";

export function AuthGatewayPage() {
  const [providers, setProviders] = useState<AuthProvider[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [username, setUsername] = useState("");
  const [password, setPassword] = useState("");
  const [submitting, setSubmitting] = useState(false);
  const navigate = useNavigate();

  useEffect(() => {
    async function bootstrap() {
      try {
        setError(null);
        const [registry, session] = await Promise.all([authAdapter.loadProviders(), authAdapter.fetchSession()]);
        setProviders(registry.providers);
        if (session.authenticated) {
          const path = resolveRoleDefaultPath(session.user.role);
          if (!path) {
            setError("Your account role is not configured for module access.");
            return;
          }
          navigate(path, { replace: true });
        }
      } catch (err) {
        setError(toUserErrorMessage(err, USER_ERROR_COPY.sessionLoad));
      } finally {
        setLoading(false);
      }
    }

    void bootstrap();
  }, [navigate]);

  const credentialsProvider = useMemo(
    () => providers.find((provider) => provider.type === "credentials" && provider.enabled),
    [providers]
  );

  const redirectProviders = useMemo(
    () => providers.filter((provider) => provider.type === "redirect" && provider.enabled),
    [providers]
  );

  async function handleCredentialsLogin() {
    if (!credentialsProvider) {
      return;
    }

    try {
      setSubmitting(true);
      setError(null);
      await authAdapter.startProviderLogin(credentialsProvider.id, { username, password });
      const session = await authAdapter.fetchSession();
      if (!session.authenticated) {
        throw new Error("Sign in failed. Please try again.");
      }
      const path = resolveRoleDefaultPath(session.user.role);
      if (!path) {
        throw new Error("Your account role is not configured for module access.");
      }
      navigate(path, { replace: true });
    } catch (err) {
      setError(toUserErrorMessage(err, "Sign in failed. Please check your credentials and try again."));
    } finally {
      setSubmitting(false);
    }
  }

  async function handleRedirectLogin(provider: AuthProvider) {
    try {
      setError(null);
      await authAdapter.startProviderLogin(provider.id);
    } catch (err) {
      setError(toUserErrorMessage(err, "Sign in option is currently unavailable. Please try again."));
    }
  }

  return (
    <main className="app-main">
      <section className="auth-hero">
        <span className="module-badge">Session</span>
        <h1 className="module-title">Sign in to continue</h1>
        <p>Select a sign-in method and continue to your assigned module.</p>

        <Paper withBorder radius="md" p="lg" maw={460} w="100%">
          <Stack>
            {error ? <Alert color="red">{error}</Alert> : null}

            {loading ? <Text c="dimmed">Loading sign-in options...</Text> : null}

            {!loading && redirectProviders.length > 0 ? (
              <Stack>
                {redirectProviders.map((provider) => (
                  <Button key={provider.id} variant="default" onClick={() => void handleRedirectLogin(provider)}>
                    Continue with {provider.label}
                  </Button>
                ))}
              </Stack>
            ) : null}

            {!loading && credentialsProvider ? (
              <Stack>
                <TextInput
                  label="Username"
                  value={username}
                  onChange={(event) => setUsername(event.currentTarget.value)}
                  autoComplete="username"
                  required
                />
                <PasswordInput
                  label="Password"
                  value={password}
                  onChange={(event) => setPassword(event.currentTarget.value)}
                  autoComplete="current-password"
                  required
                />
                <Group justify="flex-end">
                  <Button loading={submitting} onClick={() => void handleCredentialsLogin()}>
                    Sign In
                  </Button>
                </Group>
              </Stack>
            ) : null}

            {!loading && providers.length === 0 ? (
              <Text c="dimmed">No sign-in provider is available. Contact your administrator.</Text>
            ) : null}
          </Stack>
        </Paper>
      </section>
    </main>
  );
}
