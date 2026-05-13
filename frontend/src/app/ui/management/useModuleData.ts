import { useCallback, useEffect, useState } from "react";
import { toUserErrorMessage } from "@shared/errors";

export function useModuleData<T>(
  loader: () => Promise<T>
) {
  const [loading, setLoading] = useState(true);
  const [data, setData] = useState<T | null>(null);
  const [error, setError] = useState<string | null>(null);

  const reload = useCallback(async () => {
    setLoading(true);
    setError(null);
    try {
      setData(await loader());
    } catch (err) {
      setError(toUserErrorMessage(err));
    } finally {
      setLoading(false);
    }
  }, [loader]);

  useEffect(() => {
    void reload();
  }, [reload]);

  return {
    loading,
    data,
    error,
    reload,
    setData,
  };
}
