import type { ButtonHTMLAttributes } from "react";

type ButtonVariant = "primary" | "secondary" | "ghost";

const VARIANT_CLASSES: Record<ButtonVariant, string> = {
  primary: "bg-zinc-900 text-zinc-50 hover:bg-zinc-800",
  secondary: "border border-zinc-200 bg-white hover:bg-zinc-50",
  ghost: "text-zinc-500 hover:text-zinc-950",
};

interface ButtonProps extends ButtonHTMLAttributes<HTMLButtonElement> {
  variant?: ButtonVariant;
}

export function Button({ variant = "secondary", type = "button", ...props }: ButtonProps) {
  return (
    <button
      type={type}
      className={`h-10 rounded-md px-4 text-sm font-medium disabled:cursor-not-allowed disabled:opacity-50 ${VARIANT_CLASSES[variant]}`}
      {...props}
    />
  );
}
