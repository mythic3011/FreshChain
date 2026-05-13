import React from "react";
import { createRoot } from "react-dom/client";
import { BrowserRouter, Navigate, Route, Routes } from "react-router-dom";

function Page({ title }: { title: string }) {
  return <main style={{ padding: 24, fontFamily: "system-ui" }}><h1>{title}</h1></main>;
}

function App() {
  return (
    <BrowserRouter basename="/app">
      <Routes>
        <Route path="/" element={<Navigate to="/auth" replace />} />
        <Route path="/auth" element={<Page title="Auth Module" />} />
        <Route path="/admin" element={<Page title="Admin Module" />} />
        <Route path="/inventory" element={<Page title="Inventory Module" />} />
        <Route path="/delivery" element={<Page title="Delivery Module" />} />
        <Route path="/requests" element={<Page title="Requests Module" />} />
        <Route path="/reporting" element={<Page title="Reporting Module" />} />
      </Routes>
    </BrowserRouter>
  );
}

createRoot(document.getElementById("root")!).render(
  <React.StrictMode>
    <App />
  </React.StrictMode>
);
