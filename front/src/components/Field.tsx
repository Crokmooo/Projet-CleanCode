import { useId, type ReactNode } from "react";

interface FieldProps {
  label: string;
  children: (id: string) => ReactNode;
}

export function Field({ label, children }: FieldProps) {
  const id = useId();
  return (
    <div className="flex flex-col">
      <label htmlFor={id}>{label}</label>
      {children(id)}
    </div>
  );
}
