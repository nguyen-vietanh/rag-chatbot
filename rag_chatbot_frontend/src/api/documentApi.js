import axiosClient from "./axiosClient";
import { conversationPath } from "./conversationApi";

export const uploadConversationDocuments = (conversationId, formData) => {
    return axiosClient.post(`${conversationPath(conversationId)}/documents`, formData);
};

export const getConversationDocuments = (conversationId) => {
    return axiosClient.get(`${conversationPath(conversationId)}/documents`);
};

export const deleteConversationDocument = (conversationId, documentId) => {
    return axiosClient.delete(`${conversationPath(conversationId)}/documents/${encodeURIComponent(documentId)}`);
};

export const deleteConversationDocuments = (conversationId) => {
    return axiosClient.delete(`${conversationPath(conversationId)}/documents`);
};
