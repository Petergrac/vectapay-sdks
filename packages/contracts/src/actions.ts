/**
 * The backend-driven "allowed actions" contract (`docs/plan/09-phase-6-design-system.md` §6.2). A
 * resource's response carries the actions its current state actually allows; the UI renders the list
 * and never re-derives the eligibility rule itself. Keeps one definition of "can this be approved
 * right now" instead of one in the backend and a second, driftable copy in the frontend.
 */
export interface ResourceAction {
  id: string;
  label: string;
  variant: "default" | "destructive";
  confirm: boolean;
  reason?: "required";
}
